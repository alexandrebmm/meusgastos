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
private val DateFormatter = DateTimeFormatter.ofPattern("dd/MMM/yyyy", PtBr)

/** "Dezembro de 2026". */
fun YearMonth.toMonthLabel(): String =
    format(MonthFormatter).replaceFirstChar { it.titlecase(PtBr) }

/** "08/dez/2026" (sem o ponto que algumas versões do Android põem na abreviação). */
fun LocalDate.toDateLabel(): String = format(DateFormatter).replace(".", "")

/** "€ 1.234,56", no mesmo formato da planilha. */
fun BigDecimal.toEuroLabel(): String {
    val format = DecimalFormat("#,##0.00", DecimalFormatSymbols(PtBr))
    return "€ " + format.format(this)
}
