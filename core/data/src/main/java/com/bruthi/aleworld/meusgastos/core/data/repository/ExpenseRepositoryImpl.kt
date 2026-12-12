package com.bruthi.aleworld.meusgastos.core.data.repository

import android.util.Log
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.bruthi.aleworld.meusgastos.core.data.di.IoDispatcher
import com.bruthi.aleworld.meusgastos.core.data.domain.model.EditExpenseResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SettleReimbursementResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncState
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncStatus
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.mapper.byLowercaseName
import com.bruthi.aleworld.meusgastos.core.data.mapper.paymentMethodsByLowercaseName
import com.bruthi.aleworld.meusgastos.core.data.mapper.toDomain
import com.bruthi.aleworld.meusgastos.core.data.mapper.toEntity
import com.bruthi.aleworld.meusgastos.core.data.mapper.toSheetDate
import com.bruthi.aleworld.meusgastos.core.data.sync.SheetsSyncWorker
import com.bruthi.aleworld.meusgastos.core.database.CategoryDao
import com.bruthi.aleworld.meusgastos.core.database.ExpenseDao
import com.bruthi.aleworld.meusgastos.core.database.ExpenseEntity
import com.bruthi.aleworld.meusgastos.core.database.PaymentMethodDao
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.isReimbursementPlace
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptApiService
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptConfig
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_NOT_FOUND
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_UNAUTHORIZED
import com.bruthi.aleworld.meusgastos.core.network.dto.SettleReimbursementRequest
import java.io.IOException
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val dao: ExpenseDao,
    private val workManager: WorkManager,
    private val credentialsStore: CredentialsStore,
    private val categoryDao: CategoryDao,
    private val paymentMethodDao: PaymentMethodDao,
    private val appsScriptApiService: AppsScriptApiService,
    private val appsScriptConfig: AppsScriptConfig,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ExpenseRepository {

    override suspend fun addExpense(expense: Expense) {
        val originalId = dao.insert(expense.toEntity())
        if (expense.requiresReimbursement) {
            val reimbursementExpense = Expense(
                date = expense.date,
                amount = null,
                paymentMethod = null,
                category = expense.category,
                place = "ressarcimento ${expense.reimbursementPerson}",
                description = expense.place,
                requiresReimbursement = false,
                reimbursementPerson = null
            )
            // Ligado ao gasto original: fica sempre logo abaixo dele na lista.
            dao.insert(
                reimbursementExpense.toEntity().copy(
                    reimbursementOfId = originalId,
                    // Gravado negativo, como todo valor de ressarcimento (digitado positivo).
                    expectedReimbursement = expense.reimbursementAmount?.abs()?.negate()?.toPlainString(),
                ),
            )
        }
        requestSync(YearMonth.from(expense.date))
    }

    override suspend fun settleReimbursement(
        expenseId: Long,
        amount: BigDecimal,
        paymentMethod: PaymentMethod,
    ): SettleReimbursementResult = withContext(ioDispatcher) {
        val entity = dao.getById(expenseId)
            ?: return@withContext SettleReimbursementResult.Failure("Gasto não encontrado no celular.")
        // Ressarcimento é sempre negativo (dinheiro que volta), no celular e na planilha:
        // 3,00 vira -3,00.
        val amountText = amount.abs().negate().setScale(2, RoundingMode.HALF_UP).toPlainString()
        val today = LocalDate.now()

        if (entity.synced) {
            val sheetResult = settleInSheet(entity, amountText, paymentMethod, today)
            if (sheetResult != SettleReimbursementResult.Success) return@withContext sheetResult
        }

        dao.settle(expenseId, today, amountText, paymentMethod.name)
        SettleReimbursementResult.Success
    }

    /** Preenche Data ([newDate]), Preço e Forma da linha na planilha. */
    private suspend fun settleInSheet(
        entity: ExpenseEntity,
        amountText: String,
        paymentMethod: PaymentMethod,
        newDate: LocalDate,
    ): SettleReimbursementResult {
        if (!appsScriptConfig.isConfigured) {
            return SettleReimbursementResult.Failure(
                "Informe a URL do Apps Script nas Configurações.",
            )
        }
        val password = credentialsStore.get().password
        if (password.isEmpty()) {
            return SettleReimbursementResult.Failure("Configure a senha da planilha nas Configurações.")
        }

        val date = entity.date
        val response = try {
            appsScriptApiService.settleReimbursement(
                SettleReimbursementRequest(
                    token = password,
                    month = date.format(SheetsSyncWorker.SHEET_NAME_FORMATTER),
                    date = date.toString(),
                    category = entity.category,
                    place = entity.place,
                    description = entity.description,
                    amount = amountText.replace('.', ','),
                    paymentMethod = paymentMethod.label,
                    newDate = newDate.toSheetDate(),
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Falha de rede ao atualizar o ressarcimento", e)
            return SettleReimbursementResult.Failure(e.toAppsScriptErrorMessage())
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao atualizar o ressarcimento", e)
            return SettleReimbursementResult.Failure(e.toAppsScriptErrorMessage())
        }

        return when {
            response.ok -> SettleReimbursementResult.Success
            response.code == ERROR_CODE_NOT_FOUND -> SettleReimbursementResult.NotFoundInSheet
            response.code == ERROR_CODE_UNAUTHORIZED -> SettleReimbursementResult.Failure(
                "A senha salva no app não confere com a da planilha.",
            )
            else -> SettleReimbursementResult.Failure(
                "A planilha recusou a operação: ${response.error ?: "erro desconhecido"}",
            )
        }
    }

    override suspend fun getExpense(id: Long): Expense? = withContext(ioDispatcher) {
        val entity = dao.getById(id) ?: return@withContext null
        val categoriesByName = categoryDao.observeAll().first().map { it.toDomain() }.byLowercaseName()
        val paymentMethodsByName = paymentMethodDao.observeAll().first()
            .map { it.toDomain() }
            .paymentMethodsByLowercaseName()
        entity.toDomain(categoriesByName, paymentMethodsByName)
    }

    override suspend fun editExpense(expense: Expense): EditExpenseResult = withContext(ioDispatcher) {
        val entity = dao.getById(expense.id)
            ?: return@withContext EditExpenseResult.Failure("Gasto não encontrado no celular.")
        val originalMonth = YearMonth.from(entity.date)
        if (YearMonth.from(expense.date) != originalMonth) {
            return@withContext EditExpenseResult.Failure("A data precisa continuar no mesmo mês do gasto.")
        }
        // Aba em que a linha está: a do gasto ou, num ressarcimento, a do gasto original.
        val sheetMonth = entity.reimbursementOfId
            ?.let { dao.getById(it)?.date }
            ?.let { YearMonth.from(it) }
            ?: originalMonth
        // Já na planilha, mas sem o ID da linha (sincronizado antes da coluna de ID): a
        // leitura da aba traz o ID; até lá, não há como achar a linha para editar.
        if (entity.synced && entity.remoteId.isNullOrEmpty()) {
            requestSync(sheetMonth)
            return@withContext EditExpenseResult.Failure(
                "Este gasto ainda não tem a identificação da planilha. Aguarde a " +
                    "sincronização do mês (com internet) e tente de novo.",
            )
        }
        // Linha de ressarcimento: o valor continua negativo, mesmo editado como positivo.
        val isReimbursement = entity.reimbursementOfId != null || isReimbursementPlace(expense.place)
        val amount = expense.amount?.let { if (isReimbursement) it.abs().negate() else it }
        dao.updateEdited(
            id = entity.id,
            date = expense.date,
            amount = amount?.setScale(2, RoundingMode.HALF_UP)?.toPlainString(),
            paymentMethod = expense.paymentMethod?.name,
            category = expense.category.name,
            place = expense.place,
            description = expense.description,
        )
        requestSync(sheetMonth)
        EditExpenseResult.Success
    }

    override val isSyncing: Flow<Boolean> =
        workManager.getWorkInfosForUniqueWorkFlow(SheetsSyncWorker.WORK_NAME)
            .map { infos -> infos.any { it.state == WorkInfo.State.RUNNING } }

    override val syncStatus: Flow<SyncStatus> = combine(
        dao.observePendingCount(),
        workManager.getWorkInfosForUniqueWorkFlow(SheetsSyncWorker.WORK_NAME),
    ) { pendingCount, infos ->
        val state = when {
            infos.any { it.state == WorkInfo.State.RUNNING } -> SyncState.RUNNING
            infos.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED } ->
                SyncState.WAITING
            infos.lastOrNull()?.state == WorkInfo.State.FAILED -> SyncState.FAILED
            else -> SyncState.IDLE
        }
        SyncStatus(
            pendingCount = pendingCount,
            state = state,
            errorMessage = if (state == SyncState.FAILED) {
                infos.lastOrNull()?.outputData?.getString(SheetsSyncWorker.KEY_ERROR)
                    ?: UNEXPECTED_ERROR_MESSAGE
            } else {
                null
            },
        )
    }

    override fun observeExpenses(month: YearMonth): Flow<List<Expense>> =
        combine(
            dao.observeBetween(month.atDay(1), month.atEndOfMonth()),
            categoryDao.observeAll(),
            paymentMethodDao.observeAll(),
        ) { entities, categories, paymentMethods ->
            // As cores (e as regras) de cada Área e Forma vêm das tabelas delas.
            val categoriesByName = categories.map { it.toDomain() }.byLowercaseName()
            val paymentMethodsByName =
                paymentMethods.map { it.toDomain() }.paymentMethodsByLowercaseName()
            entities.map { it.toDomain(categoriesByName, paymentMethodsByName) }
        }

    override fun observeMonthsWithExpenses(): Flow<List<YearMonth>> =
        dao.observeMonthsWithExpenses().map { months -> months.map(YearMonth::parse) }

    override fun requestSync(month: YearMonth) {
        workManager.enqueueUniqueWork(
            SheetsSyncWorker.WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            SheetsSyncWorker.oneTimeRequest(month),
        )
    }

    private companion object {
        const val TAG = "ExpenseRepository"
    }
}
