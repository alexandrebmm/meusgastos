package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import com.bruthi.aleworld.meusgastos.core.model.BudgetLevel
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel

/**
 * Aviso exibido depois de salvar um gasto cuja Área chegou a 80% do orçamento do mês ou
 * passou dele; null abaixo de 80%. Com [hideAmounts], só a %.
 */
fun budgetWarningMessage(progress: BudgetProgress, hideAmounts: Boolean): String? {
    val name = progress.category.name
    val amounts = if (hideAmounts) {
        ""
    } else {
        " (${progress.spent.toEuroLabel()} de ${progress.monthlyLimit.toEuroLabel()})"
    }
    return when (progress.level) {
        BudgetLevel.OK -> null
        BudgetLevel.WARNING -> "Despesa salva. $name: ${progress.percent}% do orçamento do mês$amounts."
        BudgetLevel.EXCEEDED -> "Despesa salva. $name passou do orçamento do mês: ${progress.percent}%$amounts."
    }
}
