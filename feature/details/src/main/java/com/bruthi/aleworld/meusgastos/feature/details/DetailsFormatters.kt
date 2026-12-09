package com.bruthi.aleworld.meusgastos.feature.details

import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PtBr = Locale("pt", "BR")

private val MonthYearFormatter = DateTimeFormatter.ofPattern("MMMM/yyyy", PtBr)

/** "Janeiro/2026". */
fun YearMonth.toMonthYearLabel(): String =
    format(MonthYearFormatter).replaceFirstChar { it.titlecase(PtBr) }
