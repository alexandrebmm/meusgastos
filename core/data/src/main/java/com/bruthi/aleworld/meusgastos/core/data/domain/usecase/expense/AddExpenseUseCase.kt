package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.model.Expense
import javax.inject.Inject

/** Grava um gasto no celular e agenda o envio à planilha. */
class AddExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {
    suspend operator fun invoke(expense: Expense) = repository.addExpense(expense)
}
