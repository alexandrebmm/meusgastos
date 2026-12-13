package com.bruthi.aleworld.meusgastos.core.data.repository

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
import com.bruthi.aleworld.meusgastos.core.data.sync.SheetsSyncWorker
import com.bruthi.aleworld.meusgastos.core.data.sync.appErrorFromCode
import com.bruthi.aleworld.meusgastos.core.database.CategoryDao
import com.bruthi.aleworld.meusgastos.core.database.ExpenseDao
import com.bruthi.aleworld.meusgastos.core.database.PaymentMethodDao
import com.bruthi.aleworld.meusgastos.core.database.PendingOperationDao
import com.bruthi.aleworld.meusgastos.core.database.PendingOperationEntity
import com.bruthi.aleworld.meusgastos.core.database.SheetMonthDao
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.isReimbursementPlace
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton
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
    private val categoryDao: CategoryDao,
    private val paymentMethodDao: PaymentMethodDao,
    private val pendingOperationDao: PendingOperationDao,
    private val sheetMonthDao: SheetMonthDao,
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
            ?: return@withContext SettleReimbursementResult.Failure(AppError.ExpenseNotFound)
        // Ressarcimento é sempre negativo (dinheiro que volta), no celular e na planilha:
        // 3,00 vira -3,00.
        val amountText = amount.abs().negate().setScale(2, RoundingMode.HALF_UP).toPlainString()
        val today = LocalDate.now()
        // Aba em que a linha está: a do gasto original (o ressarcimento fica logo abaixo dele).
        val sheetDate = entity.reimbursementOfId?.let { dao.getById(it)?.date } ?: entity.date
        // Mês encerrado: só para consulta.
        if (sheetMonthDao.isClosed(YearMonth.from(sheetDate).toString())) {
            return@withContext SettleReimbursementResult.Failure(AppError.MonthClosed)
        }

        if (entity.synced) {
            // A linha é achada na planilha pelos dados de antes (data, Área, Local e Descrição).
            pendingOperationDao.insert(
                PendingOperationEntity(
                    type = PendingOperationEntity.TYPE_SETTLE_REIMBURSEMENT,
                    sheetMonth = sheetDate.format(SheetsSyncWorker.SHEET_NAME_FORMATTER),
                    originalDate = entity.date.toString(),
                    category = entity.category,
                    place = entity.place,
                    description = entity.description,
                    amount = amountText,
                    paymentMethod = paymentMethod.label,
                    newDate = today.toString(),
                ),
            )
        }
        dao.settle(expenseId, today, amountText, paymentMethod.name)
        requestSync(YearMonth.from(sheetDate))
        SettleReimbursementResult.Success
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
            ?: return@withContext EditExpenseResult.Failure(AppError.ExpenseNotFound)
        val originalMonth = YearMonth.from(entity.date)
        if (YearMonth.from(expense.date) != originalMonth) {
            return@withContext EditExpenseResult.Failure(AppError.DateMustStayInMonth)
        }
        // Aba em que a linha está: a do gasto ou, num ressarcimento, a do gasto original.
        val sheetMonth = entity.reimbursementOfId
            ?.let { dao.getById(it)?.date }
            ?.let { YearMonth.from(it) }
            ?: originalMonth
        // Mês encerrado: só para consulta.
        if (sheetMonthDao.isClosed(sheetMonth.toString())) {
            return@withContext EditExpenseResult.Failure(AppError.MonthClosed)
        }
        // Já na planilha, mas sem o ID da linha (sincronizado antes da coluna de ID): a
        // leitura da aba traz o ID; até lá, não há como achar a linha para editar.
        if (entity.synced && entity.remoteId.isNullOrEmpty()) {
            requestSync(sheetMonth)
            return@withContext EditExpenseResult.Failure(
                AppError.MissingSheetRowId,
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
        pendingOperationDao.observePendingCount(),
        pendingOperationDao.observeFailed(),
        workManager.getWorkInfosForUniqueWorkFlow(SheetsSyncWorker.WORK_NAME),
    ) { pendingExpenses, pendingOperations, failedOperations, infos ->
        val state = when {
            infos.any { it.state == WorkInfo.State.RUNNING } -> SyncState.RUNNING
            infos.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED } ->
                SyncState.WAITING
            infos.lastOrNull()?.state == WorkInfo.State.FAILED -> SyncState.FAILED
            else -> SyncState.IDLE
        }
        SyncStatus(
            pendingCount = pendingExpenses + pendingOperations,
            state = state,
            failedOperationCount = failedOperations.size,
            failedOperationError = failedOperations.firstOrNull()?.let { appErrorFromCode(it.errorCode) },
            error = if (state == SyncState.FAILED) {
                appErrorFromCode(infos.lastOrNull()?.outputData?.getString(SheetsSyncWorker.KEY_ERROR))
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

    override suspend fun retryFailedOperations() {
        withContext(ioDispatcher) { pendingOperationDao.retryFailed() }
        requestSync()
    }

    override suspend fun discardFailedOperations() {
        withContext(ioDispatcher) { pendingOperationDao.deleteFailed() }
    }

    override fun requestSync(month: YearMonth) {
        workManager.enqueueUniqueWork(
            SheetsSyncWorker.WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            SheetsSyncWorker.oneTimeRequest(month),
        )
    }
}
