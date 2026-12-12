package com.bruthi.aleworld.meusgastos.feature.add.data.repository

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.mapper.byLowercaseName
import com.bruthi.aleworld.meusgastos.core.data.mapper.paymentMethodsByLowercaseName
import com.bruthi.aleworld.meusgastos.core.data.mapper.toDomain
import com.bruthi.aleworld.meusgastos.core.database.CategoryDao
import com.bruthi.aleworld.meusgastos.core.database.PaymentMethodDao
import com.bruthi.aleworld.meusgastos.core.database.RecurringExpenseDao
import com.bruthi.aleworld.meusgastos.feature.add.data.mapper.toDomain
import com.bruthi.aleworld.meusgastos.feature.add.data.mapper.toEntity
import com.bruthi.aleworld.meusgastos.feature.add.data.mapper.toExpense
import com.bruthi.aleworld.meusgastos.feature.add.data.recurring.RecurringExpenseScheduler
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringMode
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.firstHandledMonth
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.isDue
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringExpenseRepository
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class RoomRecurringExpenseRepository @Inject constructor(
    private val dao: RecurringExpenseDao,
    private val categoryDao: CategoryDao,
    private val paymentMethodDao: PaymentMethodDao,
    private val expenseRepository: ExpenseRepository,
    private val scheduler: RecurringExpenseScheduler,
) : RecurringExpenseRepository {

    // Abrir o app e a execução diária podem rodar juntas: o lock evita lançar duas vezes.
    private val processMutex = Mutex()

    override fun observeRecurringExpenses(): Flow<List<RecurringExpense>> =
        combine(dao.observeAll(), categoryDao.observeAll(), paymentMethodDao.observeAll()) {
                entities, categories, paymentMethods ->
            val categoriesByName = categories.map { it.toDomain() }.byLowercaseName()
            val paymentMethodsByName = paymentMethods.map { it.toDomain() }.paymentMethodsByLowercaseName()
            entities.map { it.toDomain(categoriesByName, paymentMethodsByName) }
        }

    override suspend fun getRecurringExpense(id: Long): RecurringExpense? {
        val entity = dao.getById(id) ?: return null
        return entity.toDomain(categoriesByName(), paymentMethodsByName())
    }

    override suspend fun saveRecurringExpense(recurringExpense: RecurringExpense) {
        if (recurringExpense.id == 0L) {
            val today = LocalDate.now()
            dao.insert(
                recurringExpense
                    .copy(lastHandledMonth = firstHandledMonth(recurringExpense.dayOfMonth, today))
                    .toEntity(),
            )
        } else {
            // Na edição, o mês já tratado continua o mesmo (o app não lança de novo).
            val current = dao.getById(recurringExpense.id)
            val lastHandledMonth = current?.lastHandledMonth?.let { YearMonth.parse(it) }
            dao.update(recurringExpense.copy(lastHandledMonth = lastHandledMonth).toEntity())
        }
        // Se já for o dia, lança ou lembra agora.
        scheduler.runNow()
    }

    override suspend fun deleteRecurringExpense(id: Long) {
        dao.delete(id)
    }

    override suspend fun processDue(today: LocalDate): List<RecurringExpense> = processMutex.withLock {
        val month = YearMonth.from(today)
        val categoriesByName = categoriesByName()
        val paymentMethodsByName = paymentMethodsByName()
        val due = dao.getAll()
            .map { it.toDomain(categoriesByName, paymentMethodsByName) }
            .filter { it.isDue(today) }
            // Automático sem valor não tem como ser lançado: vira lembrete.
            .map { if (it.mode == RecurringMode.AUTO && it.amount == null) it.copy(mode = RecurringMode.REMIND) else it }

        due.forEach { recurring ->
            if (recurring.mode == RecurringMode.AUTO) {
                expenseRepository.addExpense(recurring.toExpense(month))
            }
            dao.setLastHandledMonth(recurring.id, month.toString())
        }
        due
    }

    private suspend fun categoriesByName() =
        categoryDao.observeAll().first().map { it.toDomain() }.byLowercaseName()

    private suspend fun paymentMethodsByName() =
        paymentMethodDao.observeAll().first().map { it.toDomain() }.paymentMethodsByLowercaseName()
}
