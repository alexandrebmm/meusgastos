package com.bruthi.aleworld.meusgastos.feature.add.data.receipt

import org.junit.Assert.assertEquals
import org.junit.Test

class ReceiptRowsTest {

    @Test
    fun `lines at the same height become one row, from left to right`() {
        val rows = groupIntoRows(
            listOf(
                RecognizedLine("12,50 €", left = 400, top = 302, right = 500, bottom = 330),
                RecognizedLine("PINGO DOCE", left = 100, top = 10, right = 400, bottom = 40),
                RecognizedLine("TOTAL", left = 20, top = 300, right = 120, bottom = 328),
                RecognizedLine("Troco", left = 20, top = 360, right = 120, bottom = 388),
            ),
        )

        assertEquals(listOf("PINGO DOCE", "TOTAL 12,50 €", "Troco"), rows)
    }
}
