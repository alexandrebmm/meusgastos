package com.bruthi.aleworld.meusgastos.feature.list.presentation

import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.ExpenseFilter
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.applyFilter
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.isPendingReimbursement
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListUiStateTest {

    private val december = YearMonth.of(2026, 12)

    @Test
    fun `without selection shows the most recent month with expenses`() {
        val months = listOf(YearMonth.of(2026, 11), YearMonth.of(2026, 9))
        assertEquals(YearMonth.of(2026, 11), resolveSelectedMonth(null, months, december))
    }

    @Test
    fun `user selection holds while the month has expenses`() {
        val months = listOf(december, YearMonth.of(2026, 9))
        assertEquals(YearMonth.of(2026, 9), resolveSelectedMonth(YearMonth.of(2026, 9), months, december))
        assertEquals(december, resolveSelectedMonth(YearMonth.of(2026, 5), months, december))
    }

    @Test
    fun `without expenses uses the current month`() {
        assertEquals(december, resolveSelectedMonth(null, emptyList(), december))
    }

    @Test
    fun `total ignores expenses without amount`() {
        val expenses = listOf(expense("12.50"), expense(null), expense("112.76"))
        assertEquals(BigDecimal("125.26"), expenses.total())
    }

    @Test
    fun `total of empty list is zero`() {
        assertEquals(BigDecimal.ZERO, emptyList<Expense>().total())
    }

    @Test
    fun `euro amount in spreadsheet format`() {
        assertEquals("€ 1.234,56", BigDecimal("1234.56").toEuroLabel())
        assertEquals("€ 0,00", BigDecimal.ZERO.toEuroLabel())
    }

    @Test
    fun `day of month followed by day of week`() {
        assertEquals("08, terça-feira", LocalDate.of(2026, 12, 8).toDayLabel())
    }

    @Test
    fun `month name in pt-BR capitalized`() {
        assertEquals("Dezembro de 2026", december.toMonthLabel())
    }

    @Test
    fun `filtered percentage of total with one decimal`() {
        assertEquals(BigDecimal("12.3"), percentageOf(BigDecimal("123.45"), BigDecimal("1000.00")))
        assertEquals("12,3%", BigDecimal("12.3").toPercentLabel())
        assertEquals(null, percentageOf(BigDecimal.ZERO, BigDecimal.ZERO))
    }

    @Test
    fun `filter by payment method and category`() {
        val revolutLeisure = expense("10.00", DefaultPaymentMethods.REVOLUT, DefaultCategories.LEISURE)
        val activoLeisure = expense("20.00", DefaultPaymentMethods.ACTIVOBANK, DefaultCategories.LEISURE)
        val revolutOther = expense("30.00", DefaultPaymentMethods.REVOLUT, DefaultCategories.OTHER)
        val reimbursementRow = expense(null, null, DefaultCategories.LEISURE)
        val all = listOf(revolutLeisure, activoLeisure, revolutOther, reimbursementRow)

        val noFilter = ExpenseFilter()
        assertEquals(all, all.filter(noFilter::matches))

        val leisureOnly = ExpenseFilter(categories = setOf(DefaultCategories.LEISURE.name))
        assertEquals(listOf(revolutLeisure, activoLeisure, reimbursementRow), all.filter(leisureOnly::matches))

        val revolutAndLeisure = leisureOnly.toggle(DefaultPaymentMethods.REVOLUT)
        assertEquals(listOf(revolutLeisure), all.filter(revolutAndLeisure::matches))

        val revolutOrActivo = ExpenseFilter(
            paymentMethods = setOf(DefaultPaymentMethods.REVOLUT.name, DefaultPaymentMethods.ACTIVOBANK.name),
        )
        assertEquals(listOf(revolutLeisure, activoLeisure, revolutOther), all.filter(revolutOrActivo::matches))
    }

    @Test
    fun `show reimbursements shows each pending reimbursement with the expense above`() {
        val bakery = expense("5.00", DefaultPaymentMethods.REVOLUT, DefaultCategories.FOOD)
        val uber = expense("3.00", DefaultPaymentMethods.COVERFLEX, DefaultCategories.TRANSPORT)
        val uberReimbursement = reimbursement(DefaultCategories.TRANSPORT, "ressarcimento Thiago")
        val cinema = expense("12.00", DefaultPaymentMethods.ACTIVOBANK, DefaultCategories.LEISURE)
        val cinemaReimbursement = reimbursement(DefaultCategories.LEISURE, "Ressarcimento Thiago")
        // Ressarcimento já efetuado (com Valor e Forma): não aparece, nem o gasto acima dele.
        val dinner = expense("40.00", DefaultPaymentMethods.REVOLUT, DefaultCategories.FOOD)
        val dinnerReimbursement = reimbursement(DefaultCategories.FOOD, "ressarcimento Thiago")
            .copy(amount = BigDecimal("20.00"), paymentMethod = DefaultPaymentMethods.REVOLUT)
        val all = listOf(
            bakery, uber, uberReimbursement, cinema, cinemaReimbursement, dinner, dinnerReimbursement,
        )

        val filter = ExpenseFilter(showReimbursements = true)
        assertEquals(
            listOf(uber, uberReimbursement, cinema, cinemaReimbursement),
            all.applyFilter(filter),
        )

        // Com Área marcada, ficam os pares cujo gasto original é daquela Área.
        assertEquals(
            listOf(cinema, cinemaReimbursement),
            all.applyFilter(filter.toggle(DefaultCategories.LEISURE)),
        )
    }

    @Test
    fun `reimbursement missing amount or payment method is still pending`() {
        val row = reimbursement(DefaultCategories.FOOD, "ressarcimento Thiago")
        assertTrue(row.isPendingReimbursement)
        assertTrue(row.copy(amount = BigDecimal("1.00")).isPendingReimbursement)
        assertTrue(row.copy(paymentMethod = DefaultPaymentMethods.REVOLUT).isPendingReimbursement)
        assertFalse(
            row.copy(amount = BigDecimal("1.00"), paymentMethod = DefaultPaymentMethods.REVOLUT)
                .isPendingReimbursement,
        )
        assertFalse(expense(null, null, DefaultCategories.FOOD).isPendingReimbursement)
    }

    @Test
    fun `state sums filtered and month totals`() {
        val state = ListUiState(
            expenses = listOf(
                expense("123.45", DefaultPaymentMethods.REVOLUT, DefaultCategories.LEISURE),
                expense("876.55", DefaultPaymentMethods.ACTIVOBANK, DefaultCategories.OTHER),
            ),
            filter = ExpenseFilter(categories = setOf(DefaultCategories.LEISURE.name)),
        )
        assertEquals(BigDecimal("1000.00"), state.total)
        assertEquals(BigDecimal("123.45"), state.filteredTotal)
        assertEquals(BigDecimal("12.3"), state.filteredPercentage)
    }

    private fun reimbursement(category: ExpenseCategory, place: String) = Expense(
        date = LocalDate.of(2026, 12, 1),
        amount = null,
        paymentMethod = null,
        category = category,
        place = place,
        description = "",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )

    private fun expense(
        amount: String?,
        paymentMethod: PaymentMethod?,
        category: ExpenseCategory,
    ) = Expense(
        date = LocalDate.of(2026, 12, 1),
        amount = amount?.let(::BigDecimal),
        paymentMethod = paymentMethod,
        category = category,
        place = "",
        description = "",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )

    private fun expense(amount: String?) = Expense(
        date = LocalDate.of(2026, 12, 1),
        amount = amount?.let(::BigDecimal),
        paymentMethod = DefaultPaymentMethods.REVOLUT,
        category = DefaultCategories.OTHER,
        place = "",
        description = "",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )
}
