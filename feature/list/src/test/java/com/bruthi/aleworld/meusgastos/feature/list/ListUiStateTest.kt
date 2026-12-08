package com.bruthi.aleworld.meusgastos.feature.list

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class ListUiStateTest {

    private val december = YearMonth.of(2026, 12)

    @Test
    fun `sem escolha mostra o mes mais recente com gastos`() {
        val months = listOf(YearMonth.of(2026, 11), YearMonth.of(2026, 9))
        assertEquals(YearMonth.of(2026, 11), resolveSelectedMonth(null, months, december))
    }

    @Test
    fun `escolha do usuario vale enquanto o mes tiver gastos`() {
        val months = listOf(december, YearMonth.of(2026, 9))
        assertEquals(YearMonth.of(2026, 9), resolveSelectedMonth(YearMonth.of(2026, 9), months, december))
        assertEquals(december, resolveSelectedMonth(YearMonth.of(2026, 5), months, december))
    }

    @Test
    fun `sem nenhum gasto usa o mes atual`() {
        assertEquals(december, resolveSelectedMonth(null, emptyList(), december))
    }

    @Test
    fun `total ignora gastos sem preco`() {
        val expenses = listOf(expense("12.50"), expense(null), expense("112.76"))
        assertEquals(BigDecimal("125.26"), expenses.total())
    }

    @Test
    fun `total de lista vazia e zero`() {
        assertEquals(BigDecimal.ZERO, emptyList<Expense>().total())
    }

    @Test
    fun `valor em euro no formato da planilha`() {
        assertEquals("€ 1.234,56", BigDecimal("1234.56").toEuroLabel())
        assertEquals("€ 0,00", BigDecimal.ZERO.toEuroLabel())
    }

    @Test
    fun `dia do mes seguido do dia da semana`() {
        assertEquals("08, terça-feira", LocalDate.of(2026, 12, 8).toDayLabel())
    }

    @Test
    fun `nome do mes em pt-BR com inicial maiuscula`() {
        assertEquals("Dezembro de 2026", december.toMonthLabel())
    }

    private fun expense(amount: String?) = Expense(
        date = LocalDate.of(2026, 12, 1),
        amount = amount?.let(::BigDecimal),
        paymentMethod = PaymentMethod.REVOLUT,
        category = ExpenseCategory.OUTRO,
        place = "",
        description = "",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )
}
