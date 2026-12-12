package com.bruthi.aleworld.meusgastos.feature.details.presentation

import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PendingReimbursement
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PersonDebt
import com.bruthi.aleworld.meusgastos.feature.details.resolveForTest
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DebtReminderMessageTest {

    private val debt = PersonDebt(
        person = "Thiago",
        total = BigDecimal("5.25"),
        items = listOf(
            PendingReimbursement(1L, LocalDate.of(2026, 12, 3), "Uber", BigDecimal("2.00"), BigDecimal("4.00")),
            PendingReimbursement(2L, LocalDate.of(2026, 12, 5), "Pingo Doce", BigDecimal("3.25"), BigDecimal("6.50")),
            PendingReimbursement(3L, LocalDate.of(2026, 12, 6), "Farmácia", null, BigDecimal("18.40")),
        ),
    )

    @Test
    fun `message lists each item and the total`() {
        assertEquals(
            "Oi, Thiago! Segue o que está pendente de ressarcimento (total: € 5,25):\n" +
                "• 03/12/2026 – Uber: € 2,00\n" +
                "• 05/12/2026 – Pingo Doce: € 3,25\n" +
                "• 06/12/2026 – Farmácia: valor a confirmar",
            debtReminderMessage(debt).resolveForTest(),
        )
    }

    @Test
    fun `headline and summary`() {
        assertEquals("Thiago te deve € 5,25", debt.headline(hideAmounts = false).resolveForTest())
        assertEquals("Thiago te deve € •,••", debt.headline(hideAmounts = true).resolveForTest())
        assertEquals("3 ressarcimentos pendentes, 1 a confirmar", debt.itemsSummary().resolveForTest())
    }

    @Test
    fun `person with only amounts to confirm`() {
        val unknown = PersonDebt("Ana", BigDecimal.ZERO, listOf(debt.items.last()))

        assertEquals("Ana: valor a confirmar", unknown.headline(hideAmounts = false).resolveForTest())
        assertEquals("1 ressarcimento pendente, 1 a confirmar", unknown.itemsSummary().resolveForTest())
    }

    @Test
    fun `charge dialog starts with the confirmed amounts and needs every amount`() {
        val state = ChargeDialogState.from(debt)

        assertEquals("2,00", state.amountTexts[1L])
        assertEquals("", state.amountTexts[3L])
        assertFalse(state.isValid)

        val filled = state.copy(amountTexts = state.amountTexts + (3L to "9,20"))
        assertTrue(filled.isValid)
        assertEquals(BigDecimal("14.45"), filled.total)
        assertEquals(BigDecimal("9.20"), filled.confirmedAmounts()[3L])
        assertEquals(BigDecimal("14.45"), filled.confirmedDebt().total)
    }

    @Test
    fun `charge dialog refuses an amount above the original expense`() {
        val state = ChargeDialogState.from(debt).let { it.copy(amountTexts = it.amountTexts + (3L to "18,41")) }

        assertEquals("No máximo € 18,40", state.errorOf(debt.items[2])?.resolveForTest())
        assertFalse(state.isValid)
    }

    @Test
    fun `person without name is shown as Sem nome`() {
        val noName = PersonDebt("", BigDecimal("1.00"), listOf(debt.items.first()))

        assertEquals("Sem nome te deve € 1,00", noName.headline(hideAmounts = false).resolveForTest())
    }
}
