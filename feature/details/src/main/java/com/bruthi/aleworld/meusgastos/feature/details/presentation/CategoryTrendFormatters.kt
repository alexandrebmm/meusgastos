package com.bruthi.aleworld.meusgastos.feature.details.presentation

import com.bruthi.aleworld.meusgastos.feature.details.domain.model.Trend
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.TrendDirection
import java.time.YearMonth

private val MonthNames = listOf(
    "janeiro", "fevereiro", "março", "abril", "maio", "junho",
    "julho", "agosto", "setembro", "outubro", "novembro", "dezembro",
)

private val ShortMonthNames = listOf(
    "jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez",
)

/** "agosto" ou, se for de outro ano que [reference], "agosto/2025". */
private fun YearMonth.toMonthName(reference: YearMonth): String {
    val name = MonthNames[monthValue - 1]
    return if (year == reference.year) name else "$name/$year"
}

/** "ago" (eixo do gráfico). */
fun YearMonth.toShortMonthLabel(): String = ShortMonthNames[monthValue - 1]

/**
 * Frase da tendência de [categoryName]: "Alimentação subindo desde agosto", "Lazer caindo
 * desde setembro", "Casa: novembro acima da média dos meses anteriores"... Sem tendência
 * (poucos meses com dados), explica por quê.
 */
fun Trend?.toTrendSentence(categoryName: String): String {
    if (this == null) return "Poucos meses completos com dados no celular para ver a tendência."
    val last = MonthNames[lastMonth.monthValue - 1]
    return when (direction) {
        TrendDirection.RISING -> "$categoryName subindo desde ${since!!.toMonthName(lastMonth)}"
        TrendDirection.FALLING -> "$categoryName caindo desde ${since!!.toMonthName(lastMonth)}"
        TrendDirection.ABOVE_AVERAGE -> "$categoryName: $last acima da média dos meses anteriores"
        TrendDirection.BELOW_AVERAGE -> "$categoryName: $last abaixo da média dos meses anteriores"
        TrendDirection.STABLE -> "$categoryName estável nos últimos meses"
    }
}
