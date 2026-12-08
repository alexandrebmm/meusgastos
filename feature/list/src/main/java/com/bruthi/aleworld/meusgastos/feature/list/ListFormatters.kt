package com.bruthi.aleworld.meusgastos.feature.list

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PtBr = Locale("pt", "BR")

private val MonthFormatter = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", PtBr)
private val DayFormatter = DateTimeFormatter.ofPattern("dd, EEEE", PtBr)

/** "Dezembro de 2026". */
fun YearMonth.toMonthLabel(): String =
    format(MonthFormatter).replaceFirstChar { it.titlecase(PtBr) }

/** "08, terça-feira": só o dia do mês e o dia da semana (o mês já está no menu). */
fun LocalDate.toDayLabel(): String = format(DayFormatter)

/** "12,3%". */
fun BigDecimal.toPercentLabel(): String {
    val format = DecimalFormat("0.0", DecimalFormatSymbols(PtBr))
    return format.format(this) + "%"
}

/** "€ 1.234,56", no mesmo formato da planilha. */
fun BigDecimal.toEuroLabel(): String {
    val format = DecimalFormat("#,##0.00", DecimalFormatSymbols(PtBr))
    return "€ " + format.format(this)
}
