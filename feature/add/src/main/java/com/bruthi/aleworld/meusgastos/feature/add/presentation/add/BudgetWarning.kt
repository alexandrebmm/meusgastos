package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import com.bruthi.aleworld.meusgastos.core.model.BudgetLevel
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText

/**
 * Aviso exibido depois de salvar um gasto cuja Área chegou a 80% do orçamento do mês ou
 * passou dele; null abaixo de 80%. Com [hideAmounts], só a %.
 */
fun budgetWarningMessage(progress: BudgetProgress, hideAmounts: Boolean): UiText? {
    val name = progress.category.name
    val amounts = if (hideAmounts) {
        "".toUiText()
    } else {
        uiText(R.string.budget_warning_amounts, progress.spent.toEuroLabel(), progress.monthlyLimit.toEuroLabel())
    }
    val percent = progress.percent.toString()
    return when (progress.level) {
        BudgetLevel.OK -> null
        BudgetLevel.WARNING -> uiText(R.string.budget_warning_near, name, percent, amounts)
        BudgetLevel.EXCEEDED -> uiText(R.string.budget_warning_exceeded, name, percent, amounts)
    }
}
