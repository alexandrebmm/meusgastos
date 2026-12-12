package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Resultado de [ExpenseRepository.editExpense]. */
sealed interface EditExpenseResult {
    data object Success : EditExpenseResult

    /** [error]: o motivo, exibido pela apresentação. */
    data class Failure(val error: AppError) : EditExpenseResult
}
