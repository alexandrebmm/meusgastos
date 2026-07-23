package com.bruthi.aleworld.meusgastos.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkRequest
import androidx.work.WorkerParameters
import com.bruthi.aleworld.meusgastos.data.BuildConfig
import com.bruthi.aleworld.meusgastos.data.local.ExpenseDao
import com.bruthi.aleworld.meusgastos.data.remote.SheetsApiService
import com.bruthi.aleworld.meusgastos.data.remote.dto.AppendValuesRequest
import com.bruthi.aleworld.meusgastos.data.repository.toSheetRow
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * Varre as despesas ainda não sincronizadas e as anexa, em um único request,
 * na planilha do Google Sheets configurada em [BuildConfig.SHEETS_SPREADSHEET_ID].
 * Se não houver conta do Google autorizada, a chamada volta 401 e o worker
 * tenta de novo mais tarde (ver [Result.retry]) - o registro já está seguro
 * no Room de qualquer forma.
 */
@HiltWorker
class SheetsSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dao: ExpenseDao,
    private val sheetsApiService: SheetsApiService,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val spreadsheetId = BuildConfig.SHEETS_SPREADSHEET_ID
        if (spreadsheetId.isBlank()) return Result.success()

        val pending = dao.getPendingSync()
        if (pending.isEmpty()) return Result.success()

        return try {
            val rows = pending.map { it.toSheetRow() }
            sheetsApiService.appendValues(
                spreadsheetId = spreadsheetId,
                range = SHEET_RANGE,
                body = AppendValuesRequest(range = SHEET_RANGE, values = rows),
            )
            pending.forEach { dao.markAsSynced(it.id) }
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val WORK_NAME = "sheets_sync"
        private const val SHEET_RANGE = "A1"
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
