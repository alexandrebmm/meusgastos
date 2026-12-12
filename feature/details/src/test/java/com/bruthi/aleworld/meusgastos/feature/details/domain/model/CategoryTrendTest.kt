package com.bruthi.aleworld.meusgastos.feature.details.domain.model

import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.Expense
import java.math.BigDecimal
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryTrendTest {

    private val current = YearMonth.of(2026, 12)

    private fun points(vararg amounts: String?): List<MonthAmount> =
        trendMonths(current, amounts.size).zip(amounts.toList()) { month, amount ->
            MonthAmount(month, amount?.let(::BigDecimal))
        }

    @Test
    fun `rising since the month the climb started, ignoring the current month`() {
        // Jul 100, Ago 90, Set 120, Out 150, Nov 160 e Dez (atual, ainda baixo) 20.
        val trend = trendOf(points("100", "90", "120", "150", "160", "20"), current)

        assertEquals(TrendDirection.RISING, trend!!.direction)
        assertEquals(YearMonth.of(2026, 8), trend.since)
        assertEquals(YearMonth.of(2026, 11), trend.lastMonth)
    }

    @Test
    fun `falling for two months in a row`() {
        val trend = trendOf(points("200", "180", "150", "0"), current)

        assertEquals(TrendDirection.FALLING, trend!!.direction)
        assertEquals(YearMonth.of(2026, 9), trend.since)
    }

    @Test
    fun `last complete month compared with the average`() {
        assertEquals(TrendDirection.ABOVE_AVERAGE, trendOf(points("100", "120", "100", "150", "0"), current)!!.direction)
        assertEquals(TrendDirection.BELOW_AVERAGE, trendOf(points("100", "80", "100", "60", "0"), current)!!.direction)
        assertEquals(TrendDirection.STABLE, trendOf(points("100", "105", "98", "102", "0"), current)!!.direction)
    }

    @Test
    fun `a month without data breaks the streak, and few months give no trend`() {
        assertEquals(TrendDirection.STABLE, trendOf(points("100", "110", null, "120", "125", "0"), current)!!.direction)
        assertNull(trendOf(points(null, null, "100", "120", "0"), current))
    }

    @Test
    fun `sums the area by month and marks months that are not on the phone`() {
        val food = DefaultCategories.FOOD
        fun expense(month: YearMonth, amount: String?, category: com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory = food) =
            Expense(
                date = month.atDay(5),
                amount = amount?.let(::BigDecimal),
                paymentMethod = DefaultPaymentMethods.REVOLUT,
                category = category,
                place = "Pingo Doce",
                description = "",
                requiresReimbursement = false,
                reimbursementPerson = null,
            )
        val october = YearMonth.of(2026, 10)
        val november = YearMonth.of(2026, 11)

        val trend = buildCategoryTrend(
            category = food.copy(name = food.name.uppercase()),
            months = trendMonths(current, 3),
            expensesByMonth = mapOf(
                november to listOf(
                    expense(november, "30.00"),
                    expense(november, "-10.00"),
                    expense(november, null),
                    expense(november, "99.00", DefaultCategories.COMMUNICATION),
                ),
            ),
            monthsOnDevice = setOf(november),
            monthlyLimit = BigDecimal("400"),
            currentMonth = current,
        )

        assertEquals(listOf(october, november, current), trend.months.map { it.month })
        assertNull(trend.months[0].amount)
        assertEquals(BigDecimal("20.00"), trend.months[1].amount)
        assertEquals(BigDecimal.ZERO, trend.months[2].amount)
        assertEquals(BigDecimal("400"), trend.monthlyLimit)
        assertTrue(trend.hasMissingMonths)
        assertNull(trend.trend)
    }
}
