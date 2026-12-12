package com.bruthi.aleworld.meusgastos.feature.add.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringExpenseRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Todos os gastos recorrentes, pelo dia do mês. */
class ObserveRecurringExpensesUseCase @Inject constructor(
    private val repository: RecurringExpenseRepository,
) {
    operator fun invoke(): Flow<List<RecurringExpense>> = repository.observeRecurringExpenses()
}
