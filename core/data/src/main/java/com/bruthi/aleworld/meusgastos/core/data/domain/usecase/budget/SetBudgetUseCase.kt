package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.budget

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.BudgetRepository
import java.math.BigDecimal
import javax.inject.Inject

/** Define o limite mensal de uma Área; null (ou zero) tira o orçamento. */
class SetBudgetUseCase @Inject constructor(
    private val repository: BudgetRepository,
) {
    suspend operator fun invoke(categoryName: String, monthlyLimit: BigDecimal?) =
        repository.setBudget(categoryName, monthlyLimit)
}
