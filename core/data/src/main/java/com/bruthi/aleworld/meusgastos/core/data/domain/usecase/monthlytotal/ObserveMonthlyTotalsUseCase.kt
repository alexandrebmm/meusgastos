package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.monthlytotal

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import com.bruthi.aleworld.meusgastos.core.model.MonthlyTotal
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Totais mês a mês (celular e abas da planilha), do mais recente para o mais antigo. */
class ObserveMonthlyTotalsUseCase @Inject constructor(
    private val repository: MonthlyTotalRepository,
) {
    operator fun invoke(): Flow<List<MonthlyTotal>> = repository.observeMonthlyTotals()
}
