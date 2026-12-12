package com.bruthi.aleworld.meusgastos.feature.add.data.recurring

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringMode
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringExpenseRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Lança ou lembra os gastos recorrentes que vencem hoje (ver
 * [RecurringExpenseRepository.processDue]) e avisa com uma notificação cada um.
 */
@HiltWorker
class RecurringExpensesWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: RecurringExpenseRepository,
    private val notifier: RecurringExpenseNotifier,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        repository.processDue().forEach { recurring ->
            when (recurring.mode) {
                RecurringMode.AUTO -> notifier.notifyLaunched(recurring)
                RecurringMode.REMIND -> notifier.notifyReminder(recurring)
            }
        }
        return Result.success()
    }
}
