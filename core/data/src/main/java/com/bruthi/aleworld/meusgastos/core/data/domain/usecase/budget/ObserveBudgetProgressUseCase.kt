package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.budget

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.BudgetRepository
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Quanto cada Área com orçamento já gastou no mês, na ordem das Áreas. */
class ObserveBudgetProgressUseCase @Inject constructor(
    private val repository: BudgetRepository,
) {
    operator fun invoke(month: YearMonth): Flow<List<BudgetProgress>> =
        repository.observeBudgetProgress(month)
}
