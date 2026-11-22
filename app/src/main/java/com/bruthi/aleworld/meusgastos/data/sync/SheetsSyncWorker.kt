package com.bruthi.aleworld.meusgastos.data.sync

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
import com.bruthi.aleworld.meusgastos.BuildConfig
import com.bruthi.aleworld.meusgastos.data.local.ExpenseDao
import com.bruthi.aleworld.meusgastos.data.local.ExpenseEntity
import com.bruthi.aleworld.meusgastos.data.remote.AppsScriptApiService
import com.bruthi.aleworld.meusgastos.data.remote.dto.SubmitExpensesRequest
import com.bruthi.aleworld.meusgastos.data.repository.toSheetRow
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Varre as despesas ainda não sincronizadas e as envia, em um único POST, para o Web App
 * do Google Apps Script configurado em [BuildConfig.APPS_SCRIPT_EXEC_URL] (ver
 * `apps-script/Code.gs`). O Apps Script sempre responde HTTP 200 em execuções normais,
 * então o sucesso é decidido pelo campo `ok` do corpo, não pela ausência de exceção.
 */
@HiltWorker
class SheetsSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dao: ExpenseDao,
    private val appsScriptApiService: AppsScriptApiService,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val execUrl = BuildConfig.APPS_SCRIPT_EXEC_URL
        val sharedSecret = BuildConfig.APPS_SCRIPT_SHARED_SECRET
        if (execUrl.isBlank() || sharedSecret.isBlank()) return Result.success()

        val pending = dao.getPendingSync()
        if (pending.isEmpty()) return Result.success()

        return try {
            val rows = pending.map { it.toSheetRow() }
            val response = appsScriptApiService.submitExpenses(
                SubmitExpensesRequest(
                    token = sharedSecret,
                    month = pending.extractSpreadsheetName(),
                    rows = rows
                ),
            )
            if (!response.ok) {
                return if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
            }
            pending.forEach { dao.markAsSynced(it.id) }
            Result.success()
        } catch (e: Exception) {
            Log.e("ALEXANDRE", "ERRO: ${e.message}")
            if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
        }
    }

    private fun List<ExpenseEntity>.extractSpreadsheetName(): String {
        val date = LocalDate.ofEpochDay(first().date)
        val formatter = DateTimeFormatter.ofPattern("MMMM/yyyy", Locale("pt", "BR"))
        return date.format(formatter)
    }

    companion object {
        const val WORK_NAME = "sheets_sync"
        private const val MAX_ATTEMPTS = 5

        fun oneTimeRequest(): OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<SheetsSyncWorker>()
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
