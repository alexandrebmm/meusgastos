package com.bruthi.aleworld.meusgastos

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.feature.add.data.recurring.RecurringExpenseScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MeusGastosApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var expenseRepository: ExpenseRepository

    @Inject
    lateinit var recurringExpenseScheduler: RecurringExpenseScheduler

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        // A cada abertura do app: envia o que estiver pendente e traz o que há na planilha.
        expenseRepository.requestSync()
        // Gastos recorrentes: confere uma vez por dia e também agora.
        recurringExpenseScheduler.scheduleDaily()
        recurringExpenseScheduler.runNow()
    }
}
