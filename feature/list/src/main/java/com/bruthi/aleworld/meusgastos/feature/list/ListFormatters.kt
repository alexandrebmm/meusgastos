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
private val FullDateFormatter = DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy", PtBr)

/** "Dezembro de 2026". */
fun YearMonth.toMonthLabel(): String =
    format(MonthFormatter).replaceFirstChar { it.titlecase(PtBr) }

/** "08, terça-feira": só o dia do mês e o dia da semana (o mês já está no menu). */
fun LocalDate.toDayLabel(): String = format(DayFormatter)

/** "Terça-feira, 08 de dezembro de 2026". */
fun LocalDate.toFullDateLabel(): String =
    format(FullDateFormatter).replaceFirstChar { it.titlecase(PtBr) }

/** "12,3%". */
fun BigDecimal.toPercentLabel(): String {
    val format = DecimalFormat("0.0", DecimalFormatSymbols(PtBr))
    return format.format(this) + "%"
}

/** "€ 1.234,56", no mesmo formato da planilha. */
fun BigDecimal.toEuroLabel(): String = "€ " + toAmountLabel()

/** Valor como exibido: [toEuroLabel] ou, com "Ocultar valores" ligado, [HIDDEN_AMOUNT]. */
fun BigDecimal.toEuroLabel(hidden: Boolean): String = if (hidden) HIDDEN_AMOUNT else toEuroLabel()

/** Exibido no lugar dos valores com "Ocultar valores" ligado (como a senha). */
const val HIDDEN_AMOUNT = "€ ••••"

/** "1.234,56": o valor sem o símbolo do euro. */
fun BigDecimal.toAmountLabel(): String =
    DecimalFormat("#,##0.00", DecimalFormatSymbols(PtBr)).format(this)
