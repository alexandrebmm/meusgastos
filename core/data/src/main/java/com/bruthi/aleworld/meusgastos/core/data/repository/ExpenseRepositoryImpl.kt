package com.bruthi.aleworld.meusgastos.core.data.repository

import androidx.work.ExistingWorkPolicy
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.bruthi.aleworld.meusgastos.core.database.ExpenseDao
import com.bruthi.aleworld.meusgastos.core.data.sync.SheetsSyncWorker
import com.bruthi.aleworld.meusgastos.core.model.Expense
import java.math.BigDecimal
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val dao: ExpenseDao,
    private val workManager: WorkManager,
) : ExpenseRepository {

    override suspend fun addExpense(expense: Expense) {
        dao.insert(expense.toEntity())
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
            dao.insert(reimbursementExpense.toEntity())
        }
        requestSync(YearMonth.from(expense.date))
    }

    override val isSyncing: Flow<Boolean> =
        workManager.getWorkInfosForUniqueWorkFlow(SheetsSyncWorker.WORK_NAME)
            .map { infos -> infos.any { it.state == WorkInfo.State.RUNNING } }

    override fun observeExpenses(month: YearMonth): Flow<List<Expense>> =
        dao.observeBetween(month.atDay(1).toEpochDay(), month.atEndOfMonth().toEpochDay())
            .map { entities -> entities.map { it.toDomain() } }

    override fun observeMonthsWithExpenses(): Flow<List<YearMonth>> =
        dao.observeMonthsWithExpenses().map { months -> months.map(YearMonth::parse) }

    override fun requestSync(month: YearMonth) {
        workManager.enqueueUniqueWork(
            SheetsSyncWorker.WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            SheetsSyncWorker.oneTimeRequest(month),
        )
    }
}
