package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.budget

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.BudgetRepository
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import java.time.YearMonth
import javax.inject.Inject

/** O progresso de uma Área no mês agora; null se ela não tem orçamento. */
class GetBudgetProgressUseCase @Inject constructor(
    private val repository: BudgetRepository,
) {
    suspend operator fun invoke(categoryName: String, month: YearMonth): BudgetProgress? =
        repository.budgetProgress(categoryName, month)
}
