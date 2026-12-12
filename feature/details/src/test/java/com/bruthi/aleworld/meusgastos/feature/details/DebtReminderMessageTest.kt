package com.bruthi.aleworld.meusgastos.feature.details

import com.bruthi.aleworld.meusgastos.core.model.PendingReimbursement
import com.bruthi.aleworld.meusgastos.core.model.PersonDebt
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class DebtReminderMessageTest {

    private val debt = PersonDebt(
        person = "Thiago",
        total = BigDecimal("45.30"),
        items = listOf(
            PendingReimbursement(1L, LocalDate.of(2026, 12, 3), "Uber", BigDecimal("25.30")),
            PendingReimbursement(2L, LocalDate.of(2026, 12, 5), "Pingo Doce", BigDecimal("20.00")),
            PendingReimbursement(3L, LocalDate.of(2026, 12, 6), "Farmácia", null),
        ),
    )

    @Test
    fun `message lists each item and the total`() {
        assertEquals(
            "Oi, Thiago! Segue o que está pendente de ressarcimento (total: € 45,30):\n" +
                "• 03/12/2026 – Uber: € 25,30\n" +
                "• 05/12/2026 – Pingo Doce: € 20,00\n" +
                "• 06/12/2026 – Farmácia: valor a combinar",
            debtReminderMessage(debt),
        )
    }

    @Test
    fun `headline and summary`() {
        assertEquals("Thiago te deve € 45,30", debt.headline(hideAmounts = false))
        assertEquals("Thiago te deve € •,••", debt.headline(hideAmounts = true))
        assertEquals("3 ressarcimentos pendentes, 1 sem valor", debt.itemsSummary())
    }

    @Test
    fun `person with only unknown amounts`() {
        val unknown = PersonDebt("Ana", BigDecimal.ZERO, listOf(debt.items.last()))

        assertEquals("Ana tem ressarcimento pendente", unknown.headline(hideAmounts = false))
        assertEquals("1 ressarcimento pendente, 1 sem valor", unknown.itemsSummary())
    }
}
