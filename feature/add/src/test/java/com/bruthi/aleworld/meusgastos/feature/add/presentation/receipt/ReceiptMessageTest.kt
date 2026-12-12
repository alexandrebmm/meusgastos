package com.bruthi.aleworld.meusgastos.feature.add.presentation.receipt

import com.bruthi.aleworld.meusgastos.feature.add.domain.model.ReceiptData
import com.bruthi.aleworld.meusgastos.feature.add.resolveForTest
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ReceiptMessageTest {

    @Test
    fun `everything found`() {
        assertEquals(
            "Lido do recibo: € 12,50 · 05/12/2026 · \"Pingo Doce\". Confira antes de salvar.",
            receiptReadMessage(ReceiptData(BigDecimal("12.50"), LocalDate.of(2026, 12, 5), "Pingo Doce")).resolveForTest(),
        )
    }

    @Test
    fun `lists what was not found`() {
        assertEquals(
            "Lido do recibo: € 12,50. Não encontrei a data e a loja. Confira antes de salvar.",
            receiptReadMessage(ReceiptData(total = BigDecimal("12.50"))).resolveForTest(),
        )
    }
}
