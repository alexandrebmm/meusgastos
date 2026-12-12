package com.bruthi.aleworld.meusgastos.feature.details.presentation

import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class DetailsFormattersTest {

    @Test
    fun `month label has capitalized month name and year`() {
        assertEquals("Janeiro/2026", YearMonth.of(2026, 1).toMonthYearLabel())
        assertEquals("Março/2026", YearMonth.of(2026, 3).toMonthYearLabel())
        assertEquals("Dezembro/2025", YearMonth.of(2025, 12).toMonthYearLabel())
    }
}
