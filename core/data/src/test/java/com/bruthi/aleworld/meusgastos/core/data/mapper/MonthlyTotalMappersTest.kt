package com.bruthi.aleworld.meusgastos.core.data.mapper

import com.bruthi.aleworld.meusgastos.core.database.MonthlyAmountRow
import com.bruthi.aleworld.meusgastos.core.database.SheetMonthEntity
import com.bruthi.aleworld.meusgastos.core.model.MonthlyTotal
import java.math.BigDecimal
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MonthlyTotalMappersTest {

    @Test
    fun `sums the amounts of each month, most recent month first`() {
        val rows = listOf(
            MonthlyAmountRow(month = "2026-01", amount = "1.25"),
            MonthlyAmountRow(month = "2026-02", amount = "10.10"),
            MonthlyAmountRow(month = "2026-01", amount = "2.75"),
            MonthlyAmountRow(month = "2026-02", amount = "0.20"),
        )

        assertEquals(
            listOf(
                MonthlyTotal(YearMonth.of(2026, 2), BigDecimal("10.30")),
                MonthlyTotal(YearMonth.of(2026, 1), BigDecimal("4.00")),
            ),
            monthlyTotals(rows, emptyList()),
        )
    }

    @Test
    fun `rows without amount count as zero`() {
        val rows = listOf(
            MonthlyAmountRow(month = "2026-03", amount = null),
            MonthlyAmountRow(month = "2026-04", amount = "5.00"),
            MonthlyAmountRow(month = "2026-04", amount = null),
        )

        assertEquals(
            listOf(
                MonthlyTotal(YearMonth.of(2026, 4), BigDecimal("5.00")),
                MonthlyTotal(YearMonth.of(2026, 3), BigDecimal.ZERO),
            ),
            monthlyTotals(rows, emptyList()),
        )
    }

    @Test
    fun `sheet months that are not on the device come with the sheet total`() {
        val rows = listOf(MonthlyAmountRow(month = "2026-05", amount = "3.00"))
        val sheetMonths = listOf(
            SheetMonthEntity(month = "2026-05", total = "999.99"),
            SheetMonthEntity(month = "2026-04", total = "1234.56"),
            SheetMonthEntity(month = "2026-06", total = null),
        )

        assertEquals(
            listOf(
                MonthlyTotal(YearMonth.of(2026, 6), null, isOnDevice = false),
                MonthlyTotal(YearMonth.of(2026, 5), BigDecimal("3.00"), isOnDevice = true),
                MonthlyTotal(YearMonth.of(2026, 4), BigDecimal("1234.56"), isOnDevice = false),
            ),
            monthlyTotals(rows, sheetMonths),
        )
    }

    @Test
    fun `no rows means no months`() {
        assertEquals(emptyList<MonthlyTotal>(), monthlyTotals(emptyList(), emptyList()))
    }

    @Test
    fun `parses sheet tab names in any letter case`() {
        assertEquals(YearMonth.of(2026, 12), parseSheetMonthName("dezembro/2026"))
        assertEquals(YearMonth.of(2026, 3), parseSheetMonthName("Março/2026"))
        assertNull(parseSheetMonthName("modelo"))
    }

    @Test
    fun `closed months are marked, on the device or only on the sheet`() {
        val rows = listOf(MonthlyAmountRow(month = "2026-05", amount = "3.00"))
        val sheetMonths = listOf(
            SheetMonthEntity(month = "2026-05", closed = true),
            SheetMonthEntity(month = "2026-04", total = "10.00", closed = true),
            SheetMonthEntity(month = "2026-03"),
        )

        assertEquals(
            listOf(
                MonthlyTotal(YearMonth.of(2026, 5), BigDecimal("3.00"), isClosed = true),
                MonthlyTotal(YearMonth.of(2026, 4), BigDecimal("10.00"), isOnDevice = false, isClosed = true),
                MonthlyTotal(YearMonth.of(2026, 3), null, isOnDevice = false),
            ),
            monthlyTotals(rows, sheetMonths),
        )
    }
}
