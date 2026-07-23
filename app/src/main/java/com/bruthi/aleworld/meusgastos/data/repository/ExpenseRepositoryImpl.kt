package com.bruthi.aleworld.meusgastos.data.repository

import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.bruthi.aleworld.meusgastos.data.local.ExpenseDao
import com.bruthi.aleworld.meusgastos.data.sync.SheetsSyncWorker
import com.bruthi.aleworld.meusgastos.domain.model.Expense
import com.bruthi.aleworld.meusgastos.domain.repository.ExpenseRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val dao: ExpenseDao,
    private val workManager: WorkManager,
) : ExpenseRepository {

    override suspend fun addExpense(expense: Expense) {
        dao.insert(expense.toEntity())
        workManager.enqueueUniqueWork(
            SheetsSyncWorker.WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            SheetsSyncWorker.oneTimeRequest(),
        )
    }
}
