package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.model.Expense
import javax.inject.Inject

/** Um gasto do celular pelo id, ou null se não existir mais. */
class GetExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {
    suspend operator fun invoke(id: Long): Expense? = repository.getExpense(id)
}
