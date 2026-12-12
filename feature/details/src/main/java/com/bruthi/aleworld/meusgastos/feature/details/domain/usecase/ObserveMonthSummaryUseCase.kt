package com.bruthi.aleworld.meusgastos.feature.details.domain.usecase

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.MonthSummary
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.buildMonthSummary
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Resumo de [month] (ver [buildMonthSummary]): totais por Área e por Forma a partir dos
 * gastos do celular e a comparação com o mês anterior. Se o mês anterior não estiver no
 * celular, o total dele vem da aba da planilha (quando já foi trazido em "Detalhes").
 */
class ObserveMonthSummaryUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val monthlyTotalRepository: MonthlyTotalRepository,
) {
    operator fun invoke(month: YearMonth): Flow<MonthSummary> {
        val previous = month.minusMonths(1)
        return combine(
            expenseRepository.observeExpenses(month),
            expenseRepository.observeExpenses(previous),
            monthlyTotalRepository.observeMonthlyTotals(),
        ) { expenses, previousExpenses, monthlyTotals ->
            buildMonthSummary(
                month = month,
                expenses = expenses,
                previousExpenses = previousExpenses.takeIf { it.isNotEmpty() },
                previousSheetTotal = monthlyTotals.firstOrNull { it.month == previous }?.total,
            )
        }
    }
}
