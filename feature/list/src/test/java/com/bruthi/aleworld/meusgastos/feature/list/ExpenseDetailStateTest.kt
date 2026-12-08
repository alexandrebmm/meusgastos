package com.bruthi.aleworld.meusgastos.feature.list

import com.bruthi.aleworld.meusgastos.core.model.Expense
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
        category = ExpenseCategory.LAZER,
        place = "Ressarcimento Thiago",
        description = "Restaurante",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )

    @Test
    fun `gasto com valor nao e ressarcimento pendente`() {
        val state = ExpenseDetailState(reimbursement.copy(amount = BigDecimal("10.00")))
        assertFalse(state.isPendingReimbursement)
        assertFalse(state.canSettle)
    }

    @Test
    fun `ressarcido so fica ativo com valor e forma`() {
        val state = ExpenseDetailState(reimbursement)
        assertTrue(state.isPendingReimbursement)
        assertFalse(state.canSettle)
        assertFalse(state.copy(amountText = "44,95").canSettle)
        assertFalse(state.copy(paymentMethod = PaymentMethod.REVOLUT).canSettle)
        assertTrue(state.copy(amountText = "44,95", paymentMethod = PaymentMethod.REVOLUT).canSettle)
    }

    @Test
    fun `valor zero nao conta e salvando desativa`() {
        val filled = ExpenseDetailState(reimbursement, amountText = "44,95", paymentMethod = PaymentMethod.REVOLUT)
        assertFalse(filled.copy(amountText = "0,00").canSettle)
        assertFalse(filled.copy(isSaving = true).canSettle)
        assertEquals(BigDecimal("44.95"), filled.amount)
    }

    @Test
    fun `data completa em pt-BR`() {
        assertEquals("Terça-feira, 08 de dezembro de 2026", LocalDate.of(2026, 12, 8).toFullDateLabel())
    }
}
