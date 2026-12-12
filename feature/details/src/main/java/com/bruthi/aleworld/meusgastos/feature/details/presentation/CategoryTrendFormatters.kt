package com.bruthi.aleworld.meusgastos.feature.details.presentation

import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.Trend
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.TrendDirection
import java.time.YearMonth

/** "agosto" ou, se for de outro ano que [reference], "agosto/2025". */
private fun YearMonth.toMonthName(reference: YearMonth): UiText {
    val name = UiText.ArrayItem(R.array.month_names, monthValue - 1)
    return if (year == reference.year) name else uiText(R.string.trend_month_with_year, name, year)
}

/** "ago" (eixo do gráfico). */
fun YearMonth.toShortMonthLabel(): UiText = UiText.ArrayItem(R.array.month_names_short, monthValue - 1)

/**
 * Frase da tendência de [categoryName]: "Alimentação subindo desde agosto", "Lazer caindo
 * desde setembro", "Casa: novembro acima da média dos meses anteriores"... Sem tendência
 * (poucos meses com dados), explica por quê.
 */
fun Trend?.toTrendSentence(categoryName: String): UiText {
    if (this == null) return uiText(R.string.trend_not_enough_data)
    val last = UiText.ArrayItem(R.array.month_names, lastMonth.monthValue - 1)
    return when (direction) {
        TrendDirection.RISING -> uiText(R.string.trend_rising, categoryName, since!!.toMonthName(lastMonth))
        TrendDirection.FALLING -> uiText(R.string.trend_falling, categoryName, since!!.toMonthName(lastMonth))
        TrendDirection.ABOVE_AVERAGE -> uiText(R.string.trend_above_average, categoryName, last)
        TrendDirection.BELOW_AVERAGE -> uiText(R.string.trend_below_average, categoryName, last)
        TrendDirection.STABLE -> uiText(R.string.trend_stable, categoryName)
    }
}
