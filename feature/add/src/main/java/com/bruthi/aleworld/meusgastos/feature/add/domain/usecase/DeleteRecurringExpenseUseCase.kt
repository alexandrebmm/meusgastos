package com.bruthi.aleworld.meusgastos.feature.add.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringExpenseRepository
import javax.inject.Inject

/** Exclui um gasto recorrente. */
class DeleteRecurringExpenseUseCase @Inject constructor(
    private val repository: RecurringExpenseRepository,
) {
    suspend operator fun invoke(id: Long) = repository.deleteRecurringExpense(id)
}
