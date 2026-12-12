package com.bruthi.aleworld.meusgastos.feature.details.presentation

import java.math.BigDecimal
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PtBr = Locale("pt", "BR")

private val MonthYearFormatter = DateTimeFormatter.ofPattern("MMMM/yyyy", PtBr)

/** "Janeiro/2026". */
fun YearMonth.toMonthYearLabel(): String =
    format(MonthYearFormatter).replaceFirstChar { it.titlecase(PtBr) }

/** "+12%", "−5%" (sinal de menos tipográfico) ou "0%". */
fun BigDecimal.toSignedPercentLabel(): String = when (signum()) {
    1 -> "+${toPlainString()}%"
    -1 -> "−${abs().toPlainString()}%"
    else -> "0%"
}

/** "34%". */
fun BigDecimal.toPercentLabel(): String = "${toPlainString()}%"
