package com.bruthi.aleworld.meusgastos.core.data.sync

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkRequest
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncStatus
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.service.SyncProblemNotifier
import com.bruthi.aleworld.meusgastos.core.data.mapper.toCategoryEntities
import com.bruthi.aleworld.meusgastos.core.data.mapper.toDomain
import com.bruthi.aleworld.meusgastos.core.data.mapper.toPaymentMethodEntities
import com.bruthi.aleworld.meusgastos.core.data.mapper.toRemote
import com.bruthi.aleworld.meusgastos.core.data.mapper.toSheetDate
import com.bruthi.aleworld.meusgastos.core.data.mapper.toSheetRow
import com.bruthi.aleworld.meusgastos.core.data.mapper.toSyncedEntityOrNull
import com.bruthi.aleworld.meusgastos.core.database.CategoryDao
import com.bruthi.aleworld.meusgastos.core.database.ExpenseDao
import com.bruthi.aleworld.meusgastos.core.database.ExpenseEntity
import com.bruthi.aleworld.meusgastos.core.database.PaymentMethodDao
import com.bruthi.aleworld.meusgastos.core.database.PendingOperationDao
import com.bruthi.aleworld.meusgastos.core.database.PendingOperationEntity
import com.bruthi.aleworld.meusgastos.core.database.SheetMonthDao
import com.bruthi.aleworld.meusgastos.core.database.SyncedRow
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.model.isReimbursementPlace
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptApiService
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptConfig
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptHtmlResponseException
import com.bruthi.aleworld.meusgastos.core.network.dto.CloseMonthRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_MONTH_CLOSED
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_MONTH_NOT_PAST
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_NOT_FOUND
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_PAYMENT_METHOD_IN_USE
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_PENDING_REIMBURSEMENTS
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_UNAUTHORIZED
import com.bruthi.aleworld.meusgastos.core.network.dto.GetCategoriesRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.GetPaymentMethodsRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.RemoteExpenseEdit
import com.bruthi.aleworld.meusgastos.core.network.dto.SetPaymentMethodsRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SettleReimbursementRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SubmitExpensesRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.UpdateExpensesRequest
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException

/**
 * Sincroniza o celular com a planilha, via Web App do Google Apps Script configurado em
 * [AppsScriptConfig] (ver `apps-script/Code.gs`), em quatro etapas:
 *
 * 1. **Envio (POST):** as despesas ainda não sincronizadas vão num único POST.
 * 1b. **Edições (POST):** os gastos editados no celular depois de enviados têm a linha
 *    atualizada na planilha (achada pelo ID da coluna H).
 * 2. **Áreas e Formas (POST):** as listas das colunas C a E (Áreas) e F a J (Formas) da aba
 *    Configurações substituem as do celular.
 * 3. **Leitura (GET):** as linhas da aba do mês pedido ([KEY_MONTH], padrão: mês atual)
 *    são lidas e substituem, no Room, as despesas já sincronizadas daquele mês. As
 *    pendentes e as de outros meses nunca são apagadas. A leitura também traz se o mês
 *    está encerrado (finalizado).
 *
 * O Apps Script sempre responde HTTP 200 em execuções normais, então o sucesso é decidido
 * pelo campo `ok` do corpo, não pela ausência de exceção.
 *
 * O token das duas requisições é a senha salva nas Configurações do app, que precisa ser
 * a mesma da célula B2 da aba "Configurações" da planilha. Sem senha salva, nada é feito
 * (os gastos ficam pendentes até a senha ser configurada). Se a planilha recusar a senha,
 * o trabalho falha de vez (tentar de novo com a mesma senha não adianta); os gastos
 * continuam pendentes e vão na próxima sincronização, depois de corrigida a senha.
 */
@HiltWorker
class SheetsSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dao: ExpenseDao,
    private val categoryDao: CategoryDao,
    private val paymentMethodDao: PaymentMethodDao,
    private val pendingOperationDao: PendingOperationDao,
    private val sheetMonthDao: SheetMonthDao,
    private val appsScriptApiService: AppsScriptApiService,
    private val appsScriptConfig: AppsScriptConfig,
    private val credentialsRepository: CredentialsRepository,
    private val syncProblemNotifier: SyncProblemNotifier,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!appsScriptConfig.isConfigured) {
            return failIfPending(AppError.MissingAppsScriptUrl)
        }

        return try {
            val token = credentialsRepository.currentPassword()
            if (token.isEmpty()) return failIfPending(AppError.MissingPassword)
            val steps = listOf<suspend () -> StepResult>(
                { pushPending(token) },
                { pushEdits(token) },
                { pushOperations(token) },
                { pullCategories(token) },
                { pullPaymentMethods(token) },
                { pullFromSheet(requestedMonth(), token) },
            )
            for (step in steps) {
                when (step()) {
                    StepResult.OK -> Unit
                    StepResult.UNAUTHORIZED -> return unauthorized()
                    StepResult.ERROR -> return retryOrFail()
                    // Tentar de novo não adianta: o mês não aceita mais gastos.
                    StepResult.MONTH_CLOSED -> return failure(AppError.MonthClosed)
                }
            }
            Result.success()
        } catch (e: AppsScriptHtmlResponseException) {
            // Página em vez de dados (implantação sem acesso público, URL errada...): tentar
            // de novo não resolve, então a sincronização para até o usuário corrigir.
            Log.e(TAG, "A planilha respondeu com HTML em vez de JSON", e)
            failure(AppError.HtmlResponse)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Falha de rede na sincronização", e)
            retryOrFail(AppError.NoConnection)
        } catch (e: Exception) {
            Log.e(TAG, "Erro na sincronização", e)
            retryOrFail()
        }
    }

    /** Envia os gastos pendentes. */
    private suspend fun pushPending(token: String): StepResult {
        val pending = dao.getPendingSync()
        if (pending.isEmpty()) return StepResult.OK

        val response = appsScriptApiService.submitExpenses(
            SubmitExpensesRequest(
                token = token,
                month = pending.extractSpreadsheetName(),
                rows = pending.map { it.toSheetRow() },
            ),
        )
        if (!response.ok) {
            Log.e("ALEXANDRE", "ERRO no envio: ${response.error}")
            if (response.code == ERROR_CODE_MONTH_CLOSED) return StepResult.MONTH_CLOSED
            return response.code.toFailure()
        }
        // Cada linha gravada ganhou um ID (número inteiro) na planilha, na mesma ordem.
        val ids = response.ids.orEmpty()
        pending.forEachIndexed { index, entity -> dao.markAsSynced(entity.id, ids.getOrNull(index)) }
        return StepResult.OK
    }

    /**
     * Envia as edições feitas no celular em gastos que já estavam na planilha. Uma linha
     * que não existe mais lá (ex.: apagada à mão) também deixa de ser pendente: a próxima
     * leitura da aba manda.
     */
    private suspend fun pushEdits(token: String): StepResult {
        val edited = dao.getPendingEdits()
        if (edited.isEmpty()) return StepResult.OK

        // Sem ID não há como achar a linha (não deveria acontecer: a edição só é aceita
        // com o ID conhecido). A edição é descartada e a planilha volta a mandar.
        val (withId, withoutId) = edited.partition { !it.remoteId.isNullOrEmpty() }
        withoutId.forEach { dao.markEditSent(it.id) }
        if (withId.isEmpty()) return StepResult.OK

        val response = appsScriptApiService.updateExpenses(
            UpdateExpensesRequest(
                token = token,
                edits = withId.map { entity ->
                    RemoteExpenseEdit(
                        id = entity.remoteId.orEmpty(),
                        month = sheetNameOf(entity),
                        row = entity.toSheetRow(),
                    )
                },
            ),
        )
        if (!response.ok) {
            Log.e(TAG, "Erro ao enviar as edições: ${response.error}")
            return response.code.toFailure()
        }
        response.notFound.orEmpty().takeIf { it.isNotEmpty() }?.let {
            Log.w(TAG, "${it.size} edição(ões) sem a linha na planilha")
        }
        withId.forEach { dao.markEditSent(it.id) }
        return StepResult.OK
    }

    /**
     * Envia a fila de operações ([PendingOperationDao]), na ordem em que foram feitas:
     * - ressarcimentos: preenche Data, Preço e Forma da linha (achada pelos dados de antes);
     * - Formas adicionadas ou removidas: grava a lista inteira do celular nas colunas F a J
     *   (uma vez só, por mais mudanças que haja) e fica com a lista que ficou gravada lá;
     * - meses finalizados: acrescenta a linha "encerrado" na aba (depois dos ressarcimentos,
     *   que vêm antes na fila). Recusado, o mês volta a ficar aberto no celular.
     * Com sucesso, a operação sai da fila. Se a planilha recusar de vez (linha não
     * encontrada, Forma com gastos lá...), ela fica marcada como recusada, com o motivo, e o
     * usuário é avisado (notificação e aviso da "Listar"); a próxima leitura da planilha
     * volta a mandar. Falha de rede interrompe tudo (exceção) e a fila fica para a próxima
     * tentativa.
     */
    private suspend fun pushOperations(token: String): StepResult {
        val pending = pendingOperationDao.getPending()
        if (pending.isEmpty()) return StepResult.OK

        pending.filter { it.type == PendingOperationEntity.TYPE_SETTLE_REIMBURSEMENT }.forEach { operation ->
            val response = appsScriptApiService.settleReimbursement(
                SettleReimbursementRequest(
                    token = token,
                    month = operation.sheetMonth.orEmpty(),
                    date = operation.originalDate.orEmpty(),
                    category = operation.category.orEmpty(),
                    place = operation.place.orEmpty(),
                    description = operation.description.orEmpty(),
                    amount = operation.amount.orEmpty().replace('.', ','),
                    paymentMethod = operation.paymentMethod.orEmpty(),
                    newDate = operation.newDate?.let { LocalDate.parse(it).toSheetDate() }.orEmpty(),
                ),
            )
            when {
                response.ok -> pendingOperationDao.delete(listOf(operation.id))
                response.code == ERROR_CODE_UNAUTHORIZED -> return StepResult.UNAUTHORIZED
                response.code == ERROR_CODE_NOT_FOUND ->
                    reject(listOf(operation), AppError.ReimbursementRowNotFound)
                response.code == ERROR_CODE_MONTH_CLOSED ->
                    reject(listOf(operation), AppError.MonthClosed)
                else -> reject(listOf(operation), AppError.SheetRejected(response.error))
            }
        }

        val paymentMethodChanges = pending.filter {
            it.type == PendingOperationEntity.TYPE_ADD_PAYMENT_METHOD ||
                it.type == PendingOperationEntity.TYPE_REMOVE_PAYMENT_METHOD
        }
        if (paymentMethodChanges.isNotEmpty()) {
            val local = paymentMethodDao.getAll().map { it.toDomain() }
            val response = appsScriptApiService.setPaymentMethods(
                SetPaymentMethodsRequest(token = token, paymentMethods = local.map { it.toRemote() }),
            )
            when {
                response.ok -> {
                    val saved = response.paymentMethods.orEmpty().toPaymentMethodEntities()
                    if (saved.isNotEmpty()) paymentMethodDao.replaceAll(saved)
                    pendingOperationDao.delete(paymentMethodChanges.map { it.id })
                }
                response.code == ERROR_CODE_UNAUTHORIZED -> return StepResult.UNAUTHORIZED
                response.code == ERROR_CODE_PAYMENT_METHOD_IN_USE ->
                    reject(paymentMethodChanges, AppError.PaymentMethodsInUse(response.inUse.orEmpty()))
                else -> reject(paymentMethodChanges, AppError.SheetRejected(response.error))
            }
        }

        pending.filter { it.type == PendingOperationEntity.TYPE_CLOSE_MONTH }.forEach { operation ->
            val response = appsScriptApiService.closeMonth(
                CloseMonthRequest(token = token, month = operation.sheetMonth.orEmpty()),
            )
            val error = when {
                response.ok -> null
                response.code == ERROR_CODE_UNAUTHORIZED -> return StepResult.UNAUTHORIZED
                response.code == ERROR_CODE_PENDING_REIMBURSEMENTS -> AppError.PendingReimbursementsInMonth
                response.code == ERROR_CODE_MONTH_NOT_PAST -> AppError.MonthNotPast
                response.code == ERROR_CODE_NOT_FOUND -> AppError.MonthSheetNotFound
                else -> AppError.SheetRejected(response.error)
            }
            if (error == null) {
                pendingOperationDao.delete(listOf(operation.id))
            } else {
                // A planilha não encerrou: o mês volta a ficar aberto no celular.
                operation.name?.let { sheetMonthDao.setClosed(it, closed = false) }
                reject(listOf(operation), error)
            }
        }
        return StepResult.OK
    }

    /** Marca [operations] como recusadas pela planilha e avisa o usuário. */
    private suspend fun reject(operations: List<PendingOperationEntity>, error: AppError) {
        Log.w(TAG, "A planilha recusou ${operations.size} operação(ões): $error")
        pendingOperationDao.markFailed(operations.map { it.id }, error.toCode())
        syncProblemNotifier.notifyRejected(error)
    }

    /**
     * Aba em que a linha está: a do mês do gasto ou, num ressarcimento, a do gasto original
     * (ele fica logo abaixo dele, mesmo com a data de outro mês).
     */
    private suspend fun sheetNameOf(entity: ExpenseEntity): String {
        val originalDate = entity.reimbursementOfId?.let { dao.getById(it)?.date }
        return (originalDate ?: entity.date).format(SHEET_NAME_FORMATTER)
    }

    /** Traz as Áreas da coluna C da aba Configurações e substitui a lista do celular. */
    private suspend fun pullCategories(token: String): StepResult {
        val response = appsScriptApiService.getCategories(GetCategoriesRequest(token = token))
        if (!response.ok) {
            Log.e(TAG, "Erro ao ler as Áreas: ${response.error}")
            return response.code.toFailure()
        }
        val categories = response.categories.orEmpty().toCategoryEntities()
        // Lista vazia não substitui nada: o celular fica com as Áreas que já tinha.
        if (categories.isNotEmpty()) categoryDao.replaceAll(categories)
        return StepResult.OK
    }

    /** Traz as Formas das colunas F a J da aba Configurações e substitui a lista do celular. */
    private suspend fun pullPaymentMethods(token: String): StepResult {
        val response = appsScriptApiService.getPaymentMethods(GetPaymentMethodsRequest(token = token))
        if (!response.ok) {
            Log.e(TAG, "Erro ao ler as Formas: ${response.error}")
            return response.code.toFailure()
        }
        val paymentMethods = response.paymentMethods.orEmpty().toPaymentMethodEntities()
        // Lista vazia não substitui nada: o celular fica com as Formas que já tinha.
        if (paymentMethods.isNotEmpty()) paymentMethodDao.replaceAll(paymentMethods)
        return StepResult.OK
    }

    /**
     * Lê a aba de [month] da planilha e substitui as despesas já sincronizadas desse mês
     * no Room.
     */
    private suspend fun pullFromSheet(month: YearMonth, token: String): StepResult {
        val response = appsScriptApiService.fetchExpenses(
            token = token,
            month = month.format(SHEET_NAME_FORMATTER),
        )
        if (!response.ok) {
            Log.e("ALEXANDRE", "ERRO na leitura: ${response.error}")
            return response.code.toFailure()
        }

        val remote = response.expenses.orEmpty()
        val entities = remote.mapNotNull { it.toSyncedEntityOrNull() }
        val ignored = remote.size - entities.size
        if (ignored > 0) {
            Log.w("ALEXANDRE", "$ignored linha(s) da planilha ignoradas (data inválida)")
        }
        val fromDate = month.atDay(1)
        val toDate = month.atEndOfMonth()
        dao.replaceSyncedBetween(fromDate, toDate, entities.toSyncedRows(fromDate..toDate))
        // A planilha diz se o mês está encerrado (um script antigo não diz: nada muda).
        response.closed?.let { sheetMonthDao.setClosed(month.toString(), it) }
        return StepResult.OK
    }

    /** Resultado de cada etapa (envio ou leitura). */
    private enum class StepResult { OK, UNAUTHORIZED, ERROR, MONTH_CLOSED }

    /** Senha recusada pela planilha vira [StepResult.UNAUTHORIZED]; o resto, [StepResult.ERROR]. */
    private fun String?.toFailure(): StepResult =
        if (this == ERROR_CODE_UNAUTHORIZED) StepResult.UNAUTHORIZED else StepResult.ERROR

    /**
     * Prepara as linhas da aba (na ordem da planilha) para gravar no Room:
     * - gastos comuns só entram se a data for do mês, mesmo que alguém tenha digitado uma
     *   data de outro mês na aba;
     * - ressarcimentos entram se vierem logo abaixo de um gasto do mês (a data deles pode
     *   ser outra: ao ressarcir, ela passa a ser a do dia) ou se a data for do mês.
     */
    private fun List<ExpenseEntity>.toSyncedRows(monthDays: ClosedRange<LocalDate>): List<SyncedRow> {
        val rows = mutableListOf<SyncedRow>()
        var followsOriginalOfMonth = false
        forEach { entity ->
            if (isReimbursementPlace(entity.place)) {
                if (followsOriginalOfMonth || entity.date in monthDays) {
                    rows += SyncedRow(entity, isReimbursement = true)
                }
            } else {
                followsOriginalOfMonth = entity.date in monthDays
                if (followsOriginalOfMonth) rows += SyncedRow(entity, isReimbursement = false)
            }
        }
        return rows
    }

    /**
     * Tenta de novo mais tarde; depois de [MAX_ATTEMPTS] tentativas, falha de vez com
     * [error] (exibido no aviso da tela "Listar").
     */
    private fun retryOrFail(error: AppError = AppError.Unexpected): Result =
        if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else failure(error)

    /** Falha de vez, guardando [error] para o aviso da tela "Listar" ([KEY_ERROR]). */
    private fun failure(error: AppError): Result = Result.failure(workDataOf(KEY_ERROR to error.toCode()))

    /** A planilha recusou a senha: tentar de novo com a mesma senha não adianta. */
    private fun unauthorized(): Result =
        failure(AppError.WrongPasswordUpdateInSettings)

    /**
     * Sem URL ou sem senha não há como sincronizar. Só é uma falha (com aviso) se houver
     * gastos esperando envio; senão, não há nada a fazer.
     */
    private suspend fun failIfPending(error: AppError): Result =
        if (dao.countPending() + pendingOperationDao.countPending() > 0) failure(error) else Result.success()

    /** Mês pedido em [KEY_MONTH] (yyyy-MM); se ausente ou inválido, o mês atual. */
    private fun requestedMonth(): YearMonth =
        inputData.getString(KEY_MONTH)
            ?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
            ?: YearMonth.now()

    private fun List<ExpenseEntity>.extractSpreadsheetName(): String =
        first().date.format(SHEET_NAME_FORMATTER)

    companion object {
        const val WORK_NAME = "sheets_sync"
        const val KEY_MONTH = "month"

        /** Motivo da falha, no resultado do trabalho (ver [SyncStatus]). */
        const val KEY_ERROR = "error"
        private const val MAX_ATTEMPTS = 5
        private const val TAG = "SheetsSyncWorker"

        /** Nome das abas da planilha: mês por extenso em pt-BR, ex.: "novembro/2026". */
        internal val SHEET_NAME_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("MMMM/yyyy", Locale("pt", "BR"))

        fun oneTimeRequest(month: YearMonth): OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<SheetsSyncWorker>()
                .setInputData(workDataOf(KEY_MONTH to month.toString()))
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build(),
                )
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS,
                )
                .build()
    }
}
