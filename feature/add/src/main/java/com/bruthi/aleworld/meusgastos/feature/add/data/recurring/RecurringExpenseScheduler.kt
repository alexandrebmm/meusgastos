package com.bruthi.aleworld.meusgastos.feature.add.data.recurring

import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.bruthi.aleworld.meusgastos.core.data.domain.service.RecurringExpensesTrigger
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Agenda o [RecurringExpensesWorker]: uma vez por dia (mesmo com o app fechado) e, com
 * [runNow], na hora (ao abrir o app e ao salvar um gasto recorrente).
 */
@Singleton
class RecurringExpenseScheduler @Inject constructor(
    private val workManager: WorkManager,
) : RecurringExpensesTrigger {

    /** Agenda a execução diária; chamar de novo não cria outra. */
    override fun scheduleDaily() {
        workManager.enqueueUniquePeriodicWork(
            DAILY_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<RecurringExpensesWorker>(1, TimeUnit.DAYS).build(),
        )
    }

    /** Confere agora se há gasto recorrente vencendo hoje. */
    override fun runNow() {
        workManager.enqueueUniqueWork(
            NOW_WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            OneTimeWorkRequestBuilder<RecurringExpensesWorker>().build(),
        )
    }

    private companion object {
        const val DAILY_WORK_NAME = "recurring-expenses-daily"
        const val NOW_WORK_NAME = "recurring-expenses-now"
    }
}
