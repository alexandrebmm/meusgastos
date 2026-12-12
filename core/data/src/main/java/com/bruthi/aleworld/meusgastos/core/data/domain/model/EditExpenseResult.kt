package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository

/** Resultado de [ExpenseRepository.editExpense]. */
sealed interface EditExpenseResult {
    data object Success : EditExpenseResult

    /** [message] já pronta para exibir ao usuário. */
    data class Failure(val message: String) : EditExpenseResult
}
