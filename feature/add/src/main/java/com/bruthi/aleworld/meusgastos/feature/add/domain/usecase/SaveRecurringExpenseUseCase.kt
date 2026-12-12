package com.bruthi.aleworld.meusgastos.feature.add.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringExpenseRepository
import javax.inject.Inject

/** Grava um gasto recorrente (novo se o id for 0) e confere na hora se já é o dia dele. */
class SaveRecurringExpenseUseCase @Inject constructor(
    private val repository: RecurringExpenseRepository,
) {
    suspend operator fun invoke(recurringExpense: RecurringExpense) =
        repository.saveRecurringExpense(recurringExpense)
}
