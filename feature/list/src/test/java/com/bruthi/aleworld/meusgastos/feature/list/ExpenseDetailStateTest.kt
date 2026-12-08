package com.bruthi.aleworld.meusgastos.feature.list

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseDetailStateTest {

    private val reimbursement = Expense(
        id = 3,
        date = LocalDate.of(2026, 12, 5),
        amount = null,
        paymentMethod = null,
        category = DefaultCategories.LEISURE,
        place = "Ressarcimento Thiago",
        description = "Restaurante",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )

    @Test
    fun `expense with amount is not a pending reimbursement`() {
        val state = ExpenseDetailState(reimbursement.copy(amount = BigDecimal("10.00")))
        assertFalse(state.isPendingReimbursement)
        assertFalse(state.canSettle)
    }

    @Test
    fun `settle is enabled only with amount and payment method`() {
        val state = ExpenseDetailState(reimbursement)
        assertTrue(state.isPendingReimbursement)
        assertFalse(state.canSettle)
        assertFalse(state.copy(amountText = "44,95").canSettle)
        assertFalse(state.copy(paymentMethod = PaymentMethod.REVOLUT).canSettle)
        assertTrue(state.copy(amountText = "44,95", paymentMethod = PaymentMethod.REVOLUT).canSettle)
    }

    @Test
    fun `only revolut activobank and montepio can receive a reimbursement`() {
        val filled = ExpenseDetailState(reimbursement, amountText = "44,95")
        PaymentMethod.entries.forEach { method ->
            val expected = method in setOf(
                PaymentMethod.REVOLUT,
                PaymentMethod.ACTIVOBANK,
                PaymentMethod.MONTEPIO,
            )
            assertEquals(method.name, expected, filled.copy(paymentMethod = method).canSettle)
        }
    }

    @Test
    fun `zero amount does not count and saving disables`() {
        val filled = ExpenseDetailState(reimbursement, amountText = "44,95", paymentMethod = PaymentMethod.REVOLUT)
        assertFalse(filled.copy(amountText = "0,00").canSettle)
        assertFalse(filled.copy(isSaving = true).canSettle)
        assertEquals(BigDecimal("44.95"), filled.amount)
    }

    @Test
    fun `suggestion is half of the immediately previous expense`() {
        val uber = reimbursement.copy(id = 1, amount = BigDecimal("3.00"), paymentMethod = PaymentMethod.COVERFLEX)
        val reimbursementRow = reimbursement.copy(id = 2)
        val expenses = listOf(uber, reimbursementRow)
        assertEquals(BigDecimal("1.50"), suggestedReimbursement(expenses, reimbursementRow))
    }

    @Test
    fun `without previous expense with amount there is no suggestion`() {
        val firstReimbursement = reimbursement.copy(id = 1)
        val secondReimbursement = reimbursement.copy(id = 2)
        assertEquals(null, suggestedReimbursement(listOf(firstReimbursement, secondReimbursement), firstReimbursement))
        assertEquals(null, suggestedReimbursement(listOf(firstReimbursement, secondReimbursement), secondReimbursement))
    }

    @Test
    fun `suggestion does not enable settle`() {
        val state = ExpenseDetailState(
            reimbursement,
            paymentMethod = PaymentMethod.REVOLUT,
            suggestedAmount = BigDecimal("1.50"),
        )
        assertFalse(state.canSettle)
    }

    @Test
    fun `full date in pt-BR`() {
        assertEquals("Terça-feira, 08 de dezembro de 2026", LocalDate.of(2026, 12, 8).toFullDateLabel())
    }
}
