package com.bruthi.aleworld.meusgastos.feature.add.domain.model

import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReceiptParserTest {

    private val today = LocalDate.of(2026, 12, 12)

    @Test
    fun `supermarket receipt uses the total to pay, not the subtotal or the change`() {
        val receipt = parseReceipt(
            listOf(
                "PINGO DOCE - DISTRIBUIÇÃO ALIMENTAR, S.A.",
                "Rua Actor António Silva, 7",
                "1649-033 Lisboa",
                "NIF 500 829 993",
                "Fatura Simplificada FS 123/4567",
                "Data: 05-12-2026 Hora: 18:32",
                "LEITE MEIO GORDO 1L 0,89",
                "PÃO DE FORMA 1,49",
                "IVA 6% 0,14",
                "SUBTOTAL 2,38",
                "TOTAL A PAGAR 2,38 €",
                "Dinheiro 5,00",
                "Troco 2,62",
            ),
            today,
        )

        assertEquals(BigDecimal("2.38"), receipt.total)
        assertEquals(LocalDate.of(2026, 12, 5), receipt.date)
        assertEquals("PINGO DOCE - DISTRIBUIÇÃO ALIMENTAR, S.A.", receipt.store)
    }

    @Test
    fun `amount on the line below the total and year-first date`() {
        val receipt = parseReceipt(
            listOf(
                "CAFÉ CENTRAL",
                "Largo do Rato 3",
                "Tel. 213 456 789",
                "Contribuinte: 123456789",
                "2 x Galão 1,60",
                "Total",
                "3,20 €",
                "Pago Cartão 3,20",
                "2026.12.10 09:15",
            ),
            today,
        )

        assertEquals(BigDecimal("3.20"), receipt.total)
        assertEquals(LocalDate.of(2026, 12, 10), receipt.date)
        assertEquals("CAFÉ CENTRAL", receipt.store)
    }

    @Test
    fun `thousands separator, percentages and invalid dates are ignored`() {
        val receipt = parseReceipt(
            listOf(
                "HOTEL MIRAMAR",
                "FATURA-RECIBO FR 2026/88",
                "TOTAL 1.234,56",
                "IVA 23,00% 230,85",
                "Data 31/11/2026 01/12/26",
            ),
            today,
        )

        assertEquals(BigDecimal("1234.56"), receipt.total)
        assertEquals(LocalDate.of(2026, 12, 1), receipt.date)
        assertEquals("HOTEL MIRAMAR", receipt.store)
    }

    @Test
    fun `without a total line, the largest amount that is not change or cash given`() {
        val receipt = parseReceipt(listOf("Padaria Lusa", "Pastel de nata 1,20", "Café 0,80", "2,00", "Dinheiro 10,00"), today)

        assertEquals(BigDecimal("2.00"), receipt.total)
    }

    @Test
    fun `a date after today is not used`() {
        val receipt = parseReceipt(listOf("Validade 31/12/2027", "Emitido 11/12/2026"), today)

        assertEquals(LocalDate.of(2026, 12, 11), receipt.date)
    }

    @Test
    fun `nothing readable`() {
        val receipt = parseReceipt(listOf("1234", "", "***"), today)

        assertNull(receipt.total)
        assertNull(receipt.date)
        assertNull(receipt.store)
        assertTrue(receipt.isEmpty)
    }
}
