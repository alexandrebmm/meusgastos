package com.bruthi.aleworld.meusgastos.core.model

import java.math.BigDecimal
import java.math.RoundingMode

/** Limite mensal de gastos de uma Área ([categoryName]); só no celular. */
data class CategoryBudget(
    val categoryName: String,
    val monthlyLimit: BigDecimal,
)

/** A partir de quantos % do limite o app avisa. */
const val BUDGET_WARNING_PERCENT = 80

/** Situação de um orçamento no mês. */
enum class BudgetLevel {
    /** Abaixo de [BUDGET_WARNING_PERCENT]. */
    OK,

    /** De [BUDGET_WARNING_PERCENT] até 100%. */
    WARNING,

    /** Passou do limite. */
    EXCEEDED,
}

/** Quanto uma Área já gastou de seu orçamento num mês. */
data class BudgetProgress(
    val category: ExpenseCategory,
    val monthlyLimit: BigDecimal,
    val spent: BigDecimal,
) {
    /** % do limite já gasto, sem casas (pode passar de 100). */
    val percent: Int
        get() = if (monthlyLimit.signum() <= 0) {
            0
        } else {
            spent.multiply(BigDecimal(100)).divide(monthlyLimit, 0, RoundingMode.HALF_UP).toInt()
        }

    /** Quanto ainda pode ser gasto (negativo se passou). */
    val remaining: BigDecimal get() = monthlyLimit.subtract(spent)

    val level: BudgetLevel
        get() = when {
            spent > monthlyLimit -> BudgetLevel.EXCEEDED
            percent >= BUDGET_WARNING_PERCENT -> BudgetLevel.WARNING
            else -> BudgetLevel.OK
        }

    /** Fração para a barra de progresso, de 0 a 1. */
    val fraction: Float
        get() = if (monthlyLimit.signum() <= 0) 0f else (spent.toFloat() / monthlyLimit.toFloat()).coerceIn(0f, 1f)
}
