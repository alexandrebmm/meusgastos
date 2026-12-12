package com.bruthi.aleworld.meusgastos.feature.details.domain.model

import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.feature.details.presentation.toSignedPercentLabel
import java.math.BigDecimal
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MonthSummaryTest {

    private val december = YearMonth.of(2026, 12)
    private val november = YearMonth.of(2026, 11)

    @Test
    fun `totals by area and payment method go from the largest to the smallest`() {
        val summary = buildMonthSummary(
            december,
            listOf(
                expense("30", DefaultCategories.LEISURE, DefaultPaymentMethods.REVOLUT),
                expense("45", DefaultCategories.FOOD, DefaultPaymentMethods.ACTIVOBANK),
                expense("25", DefaultCategories.FOOD, DefaultPaymentMethods.REVOLUT),
            ),
            previousExpenses = null,
        )

        assertEquals(BigDecimal("100"), summary.total)
        assertEquals(listOf("Alimentação", "Lazer"), summary.byCategory.map { it.category.name })
        assertEquals(BigDecimal("70"), summary.byCategory[0].total)
        assertEquals(BigDecimal("70"), summary.byCategory[0].shareOfMonth)
        assertEquals(listOf("Revolut", "ActivoBank"), summary.byPaymentMethod.map { it.paymentMethod.name })
        assertEquals(BigDecimal("55"), summary.byPaymentMethod[0].total)
    }

    @Test
    fun `area change compares with the previous month`() {
        val summary = buildMonthSummary(
            december,
            listOf(expense("112", DefaultCategories.FOOD)),
            previousExpenses = listOf(expense("100", DefaultCategories.FOOD, month = november)),
        )

        assertTrue(summary.hasPreviousDetails)
        assertEquals(BigDecimal("12"), summary.byCategory.single().changePercent)
        assertEquals(BigDecimal("12"), summary.totalChangePercent)
    }

    @Test
    fun `area only in the previous month shows a drop and a new area has no percentage`() {
        val summary = buildMonthSummary(
            december,
            listOf(expense("40", DefaultCategories.GIFT)),
            previousExpenses = listOf(expense("60", DefaultCategories.TRANSPORT, month = november)),
        )

        val gift = summary.byCategory.first { it.category == DefaultCategories.GIFT }
        val transport = summary.byCategory.first { it.category == DefaultCategories.TRANSPORT }
        assertNull(gift.changePercent)
        assertEquals(BigDecimal.ZERO, gift.previousTotal)
        assertEquals(BigDecimal.ZERO, transport.total)
        assertEquals(BigDecimal("-100"), transport.changePercent)
    }

    @Test
    fun `without the previous month on the phone, the sheet total still compares the total`() {
        val summary = buildMonthSummary(
            december,
            listOf(expense("90", DefaultCategories.FOOD)),
            previousExpenses = null,
            previousSheetTotal = BigDecimal("100"),
        )

        assertFalse(summary.hasPreviousDetails)
        assertNull(summary.byCategory.single().previousTotal)
        assertEquals(BigDecimal("-10"), summary.totalChangePercent)
    }

    @Test
    fun `expenses without amount are ignored`() {
        val summary = buildMonthSummary(
            december,
            listOf(expense("10", DefaultCategories.FOOD), expense(null, DefaultCategories.LEISURE)),
            previousExpenses = null,
        )

        assertEquals(1, summary.expenseCount)
        assertEquals(listOf("Alimentação"), summary.byCategory.map { it.category.name })
    }

    @Test
    fun `percent labels have sign`() {
        assertEquals("+12%", BigDecimal("12").toSignedPercentLabel())
        assertEquals("−5%", BigDecimal("-5").toSignedPercentLabel())
        assertEquals("0%", BigDecimal.ZERO.toSignedPercentLabel())
    }

    private fun expense(
        amount: String?,
        category: ExpenseCategory,
        paymentMethod: PaymentMethod = DefaultPaymentMethods.ACTIVOBANK,
        month: YearMonth = december,
    ) = Expense(
        date = month.atDay(5),
        amount = amount?.let { BigDecimal(it) },
        paymentMethod = paymentMethod,
        category = category,
        place = "Local",
        description = "Descrição",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )
}
