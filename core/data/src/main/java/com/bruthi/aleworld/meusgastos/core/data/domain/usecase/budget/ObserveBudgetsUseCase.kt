package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.budget

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.BudgetRepository
import com.bruthi.aleworld.meusgastos.core.model.CategoryBudget
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Os limites mensais definidos por Área. */
class ObserveBudgetsUseCase @Inject constructor(
    private val repository: BudgetRepository,
) {
    operator fun invoke(): Flow<List<CategoryBudget>> = repository.observeBudgets()
}
