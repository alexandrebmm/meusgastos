package com.bruthi.aleworld.meusgastos.core.data.recurring

import com.bruthi.aleworld.meusgastos.core.data.repository.byLowercaseName
import com.bruthi.aleworld.meusgastos.core.data.repository.paymentMethodsByLowercaseName
import com.bruthi.aleworld.meusgastos.core.data.repository.toDomain
import com.bruthi.aleworld.meusgastos.core.data.repository.toEntity
import com.bruthi.aleworld.meusgastos.core.data.repository.toExpense
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.core.model.RecurringMode
import com.bruthi.aleworld.meusgastos.core.model.dueDate
import com.bruthi.aleworld.meusgastos.core.model.firstHandledMonth
import com.bruthi.aleworld.meusgastos.core.model.isDue
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecurringExpenseRulesTest {

    private val rent = RecurringExpense(
        id = 3L,
        dayOfMonth = 5,
        amount = BigDecimal("650.00"),
        paymentMethod = DefaultPaymentMethods.ACTIVOBANK,
        category = DefaultCategories.HOUSING,
        place = "Senhorio",
        description = "Renda",
        mode = RecurringMode.AUTO,
    )

    @Test
    fun `due date uses the last day in shorter months`() {
        val day31 = rent.copy(dayOfMonth = 31)

        assertEquals(LocalDate.of(2027, 2, 28), day31.dueDate(YearMonth.of(2027, 2)))
        assertEquals(LocalDate.of(2026, 12, 31), day31.dueDate(YearMonth.of(2026, 12)))
        assertEquals(LocalDate.of(2026, 12, 5), rent.dueDate(YearMonth.of(2026, 12)))
    }

    @Test
    fun `is due from its day on, until the month is handled`() {
        assertFalse(rent.isDue(LocalDate.of(2026, 12, 4)))
        assertTrue(rent.isDue(LocalDate.of(2026, 12, 5)))
        assertTrue(rent.isDue(LocalDate.of(2026, 12, 20)))
        assertFalse(rent.copy(lastHandledMonth = YearMonth.of(2026, 12)).isDue(LocalDate.of(2026, 12, 20)))
    }

    @Test
    fun `only the current month counts, older months are not launched later`() {
        // Tratado pela última vez em outubro; em 3 de dezembro (antes do dia 5) não vence:
        // novembro, que passou sem o app rodar, não é lançado.
        val old = rent.copy(lastHandledMonth = YearMonth.of(2026, 10))

        assertFalse(old.isDue(LocalDate.of(2026, 12, 3)))
        assertTrue(old.isDue(LocalDate.of(2026, 12, 5)))
    }

    @Test
    fun `new recurring expense whose day already passed starts next month`() {
        val today = LocalDate.of(2026, 12, 11)

        assertEquals(YearMonth.of(2026, 12), firstHandledMonth(dayOfMonth = 5, today = today))
        assertNull(firstHandledMonth(dayOfMonth = 11, today = today))
        assertNull(firstHandledMonth(dayOfMonth = 20, today = today))
    }

    @Test
    fun `expense created from a recurring one uses its due date and fields`() {
        val expense = rent.toExpense(YearMonth.of(2026, 12))

        assertEquals(LocalDate.of(2026, 12, 5), expense.date)
        assertEquals(BigDecimal("650.00"), expense.amount)
        assertEquals(DefaultPaymentMethods.ACTIVOBANK, expense.paymentMethod)
        assertEquals(DefaultCategories.HOUSING, expense.category)
        assertEquals("Senhorio", expense.place)
        assertEquals("Renda", expense.description)
        assertFalse(expense.requiresReimbursement)
    }

    @Test
    fun `entity round trip keeps every field`() {
        val stored = rent.copy(lastHandledMonth = YearMonth.of(2026, 11))

        val back = stored.toEntity().toDomain(
            DefaultCategories.all.byLowercaseName(),
            DefaultPaymentMethods.all.paymentMethodsByLowercaseName(),
        )

        assertEquals(stored, back)
    }
}
