package com.bruthi.aleworld.meusgastos.core.data.repository

/** Resultado de [ExpenseRepository.editExpense]. */
sealed interface EditExpenseResult {
    data object Success : EditExpenseResult

    /** [message] já pronta para exibir ao usuário. */
    data class Failure(val message: String) : EditExpenseResult
}
