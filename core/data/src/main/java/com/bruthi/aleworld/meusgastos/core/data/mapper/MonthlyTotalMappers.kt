package com.bruthi.aleworld.meusgastos.core.data.mapper

import com.bruthi.aleworld.meusgastos.core.database.MonthlyAmountRow
import com.bruthi.aleworld.meusgastos.core.database.SheetMonthEntity
import com.bruthi.aleworld.meusgastos.core.model.MonthlyTotal
import java.math.BigDecimal
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.DateTimeParseException
import java.util.Locale

/** Lê nomes de aba como "dezembro/2026" (ou "Dezembro/2026"). */
private val SheetMonthNameParser: DateTimeFormatter = DateTimeFormatterBuilder()
    .parseCaseInsensitive()
    .appendPattern("MMMM/yyyy")
    .toFormatter(Locale("pt", "BR"))

/** "dezembro/2026" → 2026-12; null se o nome não for de um mês. */
fun parseSheetMonthName(name: String): YearMonth? =
    try {
        YearMonth.parse(name.trim(), SheetMonthNameParser)
    } catch (e: DateTimeParseException) {
        null
    }

/**
 * Junta os meses do celular ([localRows], somados por mês) com as abas da planilha
 * ([sheetMonths]) que não estão no celular, do mais recente para o mais antigo. Um mês
 * do celular só com linhas sem valor (ex.: um ressarcimento pendente) aparece com total
 * zero, assim como aparece no menu de meses da tela "Listar". Os meses marcados como
 * encerrados em [sheetMonths] vêm com [MonthlyTotal.isClosed].
 */
fun monthlyTotals(
    localRows: List<MonthlyAmountRow>,
    sheetMonths: List<SheetMonthEntity>,
): List<MonthlyTotal> {
    val closedMonths = sheetMonths.filter { it.closed }.map { YearMonth.parse(it.month) }.toSet()
    val local = localRows
        .groupBy { YearMonth.parse(it.month) }
        .map { (month, rows) ->
            MonthlyTotal(
                month = month,
                total = rows
                    .mapNotNull { it.amount?.toBigDecimalOrNull() }
                    .fold(BigDecimal.ZERO, BigDecimal::add),
                isOnDevice = true,
                isClosed = month in closedMonths,
            )
        }
    val localMonths = local.map { it.month }.toSet()
    val sheetOnly = sheetMonths
        .filter { YearMonth.parse(it.month) !in localMonths }
        .map { entity ->
            MonthlyTotal(
                month = YearMonth.parse(entity.month),
                total = entity.total?.toBigDecimalOrNull(),
                isOnDevice = false,
                isClosed = entity.closed,
            )
        }
    return (local + sheetOnly).sortedByDescending { it.month }
}
