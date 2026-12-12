package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DayFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

/**
 * "Parece repetido: já existe um gasto de € 12,50 em "Pingo Doce" hoje. Salvar mesmo
 * assim?". O dia vira "hoje", "ontem" ou "no dia 03/12/2026"; com [hideAmounts], o valor
 * aparece como "€ •,••".
 */
fun duplicateWarningMessage(expense: Expense, today: LocalDate, hideAmounts: Boolean): String {
    val amount = expense.amount?.toEuroLabel(hideAmounts).orEmpty()
    val day = when (expense.date) {
        today -> "hoje"
        today.minusDays(1) -> "ontem"
        else -> "no dia ${expense.date.format(DayFormatter)}"
    }
    return "Parece repetido: já existe um gasto de $amount em \"${expense.place.trim()}\" $day. " +
        "Salvar mesmo assim?"
}
