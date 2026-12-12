package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.model.CategoryBudget
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import java.math.BigDecimal

/**
 * Quanto cada Área com orçamento gastou entre [expenses] (os gastos de um mês, como na
 * "Listar": o ressarcimento conta na Área do gasto original, gastos sem valor não contam).
 * Na ordem de [categories]; orçamentos de Áreas que não existem mais ficam de fora.
 */
fun budgetProgress(
    budgets: List<CategoryBudget>,
    categories: List<ExpenseCategory>,
    expenses: List<Expense>,
): List<BudgetProgress> {
    val limitsByName = budgets.associate { it.categoryName.lowercase() to it.monthlyLimit }
    val spentByName = expenses
        .filter { it.amount != null }
        .groupBy { it.category.name.lowercase() }
        .mapValues { (_, group) -> group.mapNotNull { it.amount }.fold(BigDecimal.ZERO, BigDecimal::add) }
    return categories.mapNotNull { category ->
        val key = category.name.lowercase()
        val limit = limitsByName[key] ?: return@mapNotNull null
        BudgetProgress(category = category, monthlyLimit = limit, spent = spentByName[key] ?: BigDecimal.ZERO)
    }
}
