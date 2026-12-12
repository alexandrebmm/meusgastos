package com.bruthi.aleworld.meusgastos.feature.add.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringExpenseRepository
import javax.inject.Inject

/** Um gasto recorrente pelo id, ou null se não existir mais. */
class GetRecurringExpenseUseCase @Inject constructor(
    private val repository: RecurringExpenseRepository,
) {
    suspend operator fun invoke(id: Long): RecurringExpense? = repository.getRecurringExpense(id)
}
