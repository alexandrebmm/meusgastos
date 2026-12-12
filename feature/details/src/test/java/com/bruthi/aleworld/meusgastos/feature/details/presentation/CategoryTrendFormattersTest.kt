package com.bruthi.aleworld.meusgastos.feature.details.presentation

import com.bruthi.aleworld.meusgastos.feature.details.domain.model.Trend
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.TrendDirection
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryTrendFormattersTest {

    private val november = YearMonth.of(2026, 11)

    @Test
    fun `trend sentences`() {
        assertEquals(
            "Alimentação subindo desde agosto",
            Trend(TrendDirection.RISING, november, since = YearMonth.of(2026, 8)).toTrendSentence("Alimentação"),
        )
        assertEquals(
            "Lazer caindo desde dezembro/2025",
            Trend(TrendDirection.FALLING, YearMonth.of(2026, 2), since = YearMonth.of(2025, 12)).toTrendSentence("Lazer"),
        )
        assertEquals(
            "Casa: novembro acima da média dos meses anteriores",
            Trend(TrendDirection.ABOVE_AVERAGE, november).toTrendSentence("Casa"),
        )
        assertEquals("Casa estável nos últimos meses", Trend(TrendDirection.STABLE, november).toTrendSentence("Casa"))
        assertEquals(
            "Poucos meses completos com dados no celular para ver a tendência.",
            null.toTrendSentence("Casa"),
        )
    }

    @Test
    fun `short month label`() {
        assertEquals("ago", YearMonth.of(2026, 8).toShortMonthLabel())
    }
}
