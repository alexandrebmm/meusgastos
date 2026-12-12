package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DayFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

/**
 * "Parece repetido: já existe um gasto de € 12,50 em "Pingo Doce" hoje. Salvar mesmo
 * assim?". O dia vira "hoje", "ontem" ou "no dia 03/12/2026"; com [hideAmounts], o valor
 * aparece como "€ •,••".
 */
fun duplicateWarningMessage(expense: Expense, today: LocalDate, hideAmounts: Boolean): UiText {
    val amount = expense.amount?.toEuroLabel(hideAmounts).orEmpty()
    val day = when (expense.date) {
        today -> uiText(R.string.duplicate_day_today)
        today.minusDays(1) -> uiText(R.string.duplicate_day_yesterday)
        else -> uiText(R.string.duplicate_day_on, expense.date.format(DayFormatter))
    }
    return uiText(R.string.duplicate_warning, amount, expense.place.trim(), day)
}
