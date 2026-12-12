package com.bruthi.aleworld.meusgastos.feature.details.domain.model

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import java.math.BigDecimal
import java.time.YearMonth

/** Gasto de uma Área em [month]; null quando os gastos desse mês não estão no celular. */
data class MonthAmount(
    val month: YearMonth,
    val amount: BigDecimal?,
)

/** Para onde vão os gastos da Área nos últimos meses completos. */
enum class TrendDirection {
    /** Subiu pelo menos 2 meses seguidos até o último mês completo. */
    RISING,

    /** Caiu pelo menos 2 meses seguidos até o último mês completo. */
    FALLING,

    /** O último mês completo ficou mais de 15% acima da média dos anteriores. */
    ABOVE_AVERAGE,

    /** O último mês completo ficou mais de 15% abaixo da média dos anteriores. */
    BELOW_AVERAGE,

    /** Nem um nem outro. */
    STABLE,
}

/**
 * Tendência da Área. [since]: o mês em que a subida ou a queda começou ([RISING] e
 * [FALLING]); [lastMonth]: o último mês completo considerado.
 */
data class Trend(
    val direction: TrendDirection,
    val lastMonth: YearMonth,
    val since: YearMonth? = null,
)

/**
 * Evolução de uma Área: o gasto de cada mês do período (do mais antigo para o mais
 * recente), o limite do orçamento (se houver) e a tendência (null com poucos meses).
 */
data class CategoryTrend(
    val category: ExpenseCategory,
    val months: List<MonthAmount>,
    val monthlyLimit: BigDecimal?,
    val trend: Trend?,
) {
    /** Algum mês do período não está no celular. */
    val hasMissingMonths: Boolean get() = months.any { it.amount == null }

    /** Maior gasto mensal do período (zero sem nenhum). */
    val maxAmount: BigDecimal get() = months.mapNotNull { it.amount }.maxOrNull() ?: BigDecimal.ZERO
}

/** Os [count] meses até [endMonth], do mais antigo para o mais recente. */
fun trendMonths(endMonth: YearMonth, count: Int): List<YearMonth> =
    (count - 1 downTo 0).map { endMonth.minusMonths(it.toLong()) }

/**
 * Monta a evolução de [category] em [months]. [expensesByMonth] tem os gastos do celular
 * de cada mês; um mês fora de [monthsOnDevice] (e que não seja [currentMonth], que conta
 * mesmo sem gastos ainda) fica sem dados. Soma os valores dos gastos da Área (sem
 * diferenciar maiúsculas), inclusive os ressarcimentos, que são negativos.
 */
fun buildCategoryTrend(
    category: ExpenseCategory,
    months: List<YearMonth>,
    expensesByMonth: Map<YearMonth, List<Expense>>,
    monthsOnDevice: Set<YearMonth>,
    monthlyLimit: BigDecimal?,
    currentMonth: YearMonth,
): CategoryTrend {
    val points = months.map { month ->
        val onDevice = month in monthsOnDevice || month == currentMonth
        MonthAmount(
            month = month,
            amount = if (onDevice) {
                expensesByMonth[month].orEmpty()
                    .filter { it.category.name.equals(category.name, ignoreCase = true) }
                    .sumOf { it.amount ?: BigDecimal.ZERO }
            } else {
                null
            },
        )
    }
    return CategoryTrend(
        category = category,
        months = points,
        monthlyLimit = monthlyLimit?.takeIf { it.signum() > 0 },
        trend = trendOf(points, currentMonth),
    )
}

/**
 * Tendência a partir dos meses completos com dados (o mês atual, ainda em andamento, não
 * entra). Precisa de pelo menos [MIN_TREND_MONTHS]; senão, null.
 */
fun trendOf(points: List<MonthAmount>, currentMonth: YearMonth): Trend? {
    val complete = points.filter { it.month < currentMonth && it.amount != null }
    if (complete.size < MIN_TREND_MONTHS) return null
    val last = complete.last()
    val amounts = complete.map { it.amount!! }

    // Meses seguidos (sem buraco) subindo ou caindo até o último.
    var rising = 0
    var falling = 0
    for (i in complete.lastIndex downTo 1) {
        if (complete[i].month != complete[i - 1].month.plusMonths(1)) break
        val change = amounts[i].compareTo(amounts[i - 1])
        when {
            change > 0 && falling == 0 -> rising++
            change < 0 && rising == 0 -> falling++
            else -> break
        }
    }
    if (rising >= MIN_STREAK) {
        return Trend(TrendDirection.RISING, last.month, since = complete[complete.lastIndex - rising].month)
    }
    if (falling >= MIN_STREAK) {
        return Trend(TrendDirection.FALLING, last.month, since = complete[complete.lastIndex - falling].month)
    }

    val previous = amounts.dropLast(1)
    val average = previous.fold(BigDecimal.ZERO, BigDecimal::add).divide(BigDecimal(previous.size), 2, java.math.RoundingMode.HALF_UP)
    val lastAmount = amounts.last()
    val direction = when {
        average.signum() == 0 -> if (lastAmount.signum() > 0) TrendDirection.ABOVE_AVERAGE else TrendDirection.STABLE
        lastAmount > average.multiply(ABOVE_FACTOR) -> TrendDirection.ABOVE_AVERAGE
        lastAmount < average.multiply(BELOW_FACTOR) -> TrendDirection.BELOW_AVERAGE
        else -> TrendDirection.STABLE
    }
    return Trend(direction, last.month)
}

/** Mínimo de meses completos com dados para falar em tendência. */
const val MIN_TREND_MONTHS = 3

/** Quantos meses seguidos subindo (ou caindo) contam como "subindo desde". */
private const val MIN_STREAK = 2

private val ABOVE_FACTOR = BigDecimal("1.15")
private val BELOW_FACTOR = BigDecimal("0.85")
