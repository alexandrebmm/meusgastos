package com.bruthi.aleworld.meusgastos.feature.details.data.mapper

import com.bruthi.aleworld.meusgastos.core.database.PendingReimbursementRow
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PendingDebtsTest {

    @Test
    fun `sums the confirmed amounts per person, ignoring case`() {
        val debts = pendingDebts(
            listOf(
                // Gravados negativos no celular.
                row(1, "ressarcimento Thiago", expected = "-3.25", original = "6.50", originalPlace = "Pingo Doce", day = 5),
                row(2, "Ressarcimento thiago", expected = "-2.00", original = "4.00", originalPlace = "Uber", day = 3),
                row(3, "ressarcimento Maria", expected = "1.00", original = "10.00", originalPlace = "Café", day = 1),
            ),
        )

        assertEquals(listOf("Thiago", "Maria"), debts.map { it.person })
        assertEquals(BigDecimal("5.25"), debts[0].total)
        // Do mais antigo para o mais recente, com o valor do gasto original ao lado.
        assertEquals(listOf("Uber", "Pingo Doce"), debts[0].items.map { it.place })
        assertEquals(BigDecimal("4.00"), debts[0].items[0].originalAmount)
        assertEquals(BigDecimal("2.00"), debts[0].items[0].amount)
    }

    @Test
    fun `amount not confirmed yet is pending and does not count in the total`() {
        val debt = pendingDebts(
            listOf(
                row(1, "ressarcimento Thiago", expected = "3.25", original = "6.50", day = 1),
                row(2, "ressarcimento Thiago", expected = null, original = "8.00", day = 2),
            ),
        ).single()

        assertEquals(BigDecimal("3.25"), debt.total)
        assertEquals(1, debt.unknownAmountCount)
        assertNull(debt.items[1].amount)
        assertEquals(BigDecimal("8.00"), debt.items[1].originalAmount)
    }

    @Test
    fun `row without the original expense uses its own date and description`() {
        val item = pendingDebts(
            listOf(row(7, "ressarcimento Ana", description = "Farmácia", day = 9)),
        ).single().items.single()

        assertNull(item.amount)
        assertNull(item.originalAmount)
        assertEquals("Farmácia", item.place)
        assertEquals(LocalDate.of(2026, 12, 9), item.date)
    }

    @Test
    fun `rows that are not reimbursements are ignored and empty names get a placeholder`() {
        val debts = pendingDebts(
            listOf(
                row(1, "Mercado"),
                row(2, "ressarcimento", original = "5"),
            ),
        )

        assertEquals(listOf(UNKNOWN_PERSON), debts.map { it.person })
    }

    @Test
    fun `person name comes after the prefix`() {
        assertEquals("Thiago", personOf("  ressarcimento   Thiago "))
        assertEquals("João Pedro", personOf("Ressarcimento João Pedro"))
    }

    private fun row(
        id: Long,
        place: String,
        description: String = "",
        day: Int = 1,
        expected: String? = null,
        original: String? = null,
        originalPlace: String? = null,
    ) = PendingReimbursementRow(
        id = id,
        place = place,
        description = description,
        date = LocalDate.of(2026, 12, day),
        originalAmount = original,
        originalDate = if (original != null) LocalDate.of(2026, 12, day) else null,
        originalPlace = originalPlace,
        expectedAmount = expected,
    )
}
