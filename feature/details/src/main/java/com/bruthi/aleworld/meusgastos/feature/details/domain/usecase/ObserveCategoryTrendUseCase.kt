package com.bruthi.aleworld.meusgastos.feature.details.domain.usecase

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.BudgetRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.CategoryTrend
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.buildCategoryTrend
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.trendMonths
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Evolução de [ExpenseCategory] nos [monthCount] meses até [endMonth] (ver
 * [buildCategoryTrend]), a partir dos gastos do celular, com o limite do orçamento da Área.
 * Atualiza sozinha a cada mudança.
 */
class ObserveCategoryTrendUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val budgetRepository: BudgetRepository,
) {
    operator fun invoke(
        category: ExpenseCategory,
        endMonth: YearMonth,
        monthCount: Int,
        currentMonth: YearMonth = YearMonth.now(),
    ): Flow<CategoryTrend> {
        val months = trendMonths(endMonth, monthCount)
        val expenses: Flow<Array<List<Expense>>> = combine(months.map { expenseRepository.observeExpenses(it) }) { it }
        return combine(
            expenses,
            expenseRepository.observeMonthsWithExpenses(),
            budgetRepository.observeBudgets(),
        ) { perMonth, monthsOnDevice, budgets ->
            buildCategoryTrend(
                category = category,
                months = months,
                expensesByMonth = months.zip(perMonth.toList()).toMap(),
                monthsOnDevice = monthsOnDevice.toSet(),
                monthlyLimit = budgets.firstOrNull { it.categoryName.equals(category.name, ignoreCase = true) }
                    ?.monthlyLimit,
                currentMonth = currentMonth,
            )
        }
    }
}
