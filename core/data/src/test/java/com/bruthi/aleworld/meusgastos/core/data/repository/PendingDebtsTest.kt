package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.database.PendingReimbursementRow
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PendingDebtsTest {

    @Test
    fun `sums the original amounts per person, ignoring case`() {
        val debts = pendingDebts(
            listOf(
                row(1, "ressarcimento Thiago", originalAmount = "20.00", originalPlace = "Pingo Doce", day = 5),
                row(2, "Ressarcimento thiago", originalAmount = "25.30", originalPlace = "Uber", day = 3),
                row(3, "ressarcimento Maria", originalAmount = "10.00", originalPlace = "Café", day = 1),
            ),
        )

        assertEquals(listOf("Thiago", "Maria"), debts.map { it.person })
        assertEquals(BigDecimal("45.30"), debts[0].total)
        // Do mais antigo para o mais recente.
        assertEquals(listOf("Uber", "Pingo Doce"), debts[0].items.map { it.place })
    }

    @Test
    fun `row without the original expense has unknown amount and uses its own data`() {
        val debt = pendingDebts(
            listOf(row(7, "ressarcimento Ana", description = "Farmácia", day = 9)),
        ).single()

        assertEquals(BigDecimal.ZERO, debt.total)
        assertEquals(1, debt.unknownAmountCount)
        val item = debt.items.single()
        assertNull(item.amount)
        assertEquals("Farmácia", item.place)
        assertEquals(LocalDate.of(2026, 12, 9), item.date)
    }

    @Test
    fun `rows that are not reimbursements are ignored and empty names get a placeholder`() {
        val debts = pendingDebts(
            listOf(
                row(1, "Mercado", originalAmount = null),
                row(2, "ressarcimento", originalAmount = "5"),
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
        originalAmount: String? = null,
        originalPlace: String? = null,
    ) = PendingReimbursementRow(
        id = id,
        place = place,
        description = description,
        date = LocalDate.of(2026, 12, day),
        originalAmount = originalAmount,
        originalDate = if (originalAmount != null) LocalDate.of(2026, 12, day) else null,
        originalPlace = originalPlace,
    )
}
