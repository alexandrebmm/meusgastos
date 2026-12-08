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

    @Test
    fun `percentual do filtrado sobre o total com uma casa`() {
        assertEquals(BigDecimal("12.3"), percentageOf(BigDecimal("123.45"), BigDecimal("1000.00")))
        assertEquals("12,3%", BigDecimal("12.3").toPercentLabel())
        assertEquals(null, percentageOf(BigDecimal.ZERO, BigDecimal.ZERO))
    }

    @Test
    fun `filtro por forma e area`() {
        val revolutLazer = expense("10.00", PaymentMethod.REVOLUT, ExpenseCategory.LAZER)
        val activoLazer = expense("20.00", PaymentMethod.ACTIVOBANK, ExpenseCategory.LAZER)
        val revolutOutro = expense("30.00", PaymentMethod.REVOLUT, ExpenseCategory.OUTRO)
        val ressarcimento = expense(null, null, ExpenseCategory.LAZER)
        val all = listOf(revolutLazer, activoLazer, revolutOutro, ressarcimento)

        val semFiltro = ExpenseFilter()
        assertEquals(all, all.filter(semFiltro::matches))

        val soLazer = ExpenseFilter(categories = setOf(ExpenseCategory.LAZER))
        assertEquals(listOf(revolutLazer, activoLazer, ressarcimento), all.filter(soLazer::matches))

        val revolutELazer = soLazer.toggle(PaymentMethod.REVOLUT)
        assertEquals(listOf(revolutLazer), all.filter(revolutELazer::matches))

        val revolutOuActivo = ExpenseFilter(
            paymentMethods = setOf(PaymentMethod.REVOLUT, PaymentMethod.ACTIVOBANK),
        )
        assertEquals(listOf(revolutLazer, activoLazer, revolutOutro), all.filter(revolutOuActivo::matches))
    }

    @Test
    fun `ver ressarcimentos mostra cada ressarcimento com o gasto acima`() {
        val padaria = expense("5.00", PaymentMethod.REVOLUT, ExpenseCategory.ALIMENTACAO)
        val uber = expense("3.00", PaymentMethod.COVERFLEX, ExpenseCategory.TRANSPORTE)
        val ressarcimentoUber = reimbursement(ExpenseCategory.TRANSPORTE, "ressarcimento Thiago")
        val cinema = expense("12.00", PaymentMethod.ACTIVOBANK, ExpenseCategory.LAZER)
        val ressarcimentoCinema = reimbursement(ExpenseCategory.LAZER, "Ressarcimento Thiago")
        val all = listOf(padaria, uber, ressarcimentoUber, cinema, ressarcimentoCinema)

        val filter = ExpenseFilter(showReimbursements = true)
        assertEquals(
            listOf(uber, ressarcimentoUber, cinema, ressarcimentoCinema),
            all.applyFilter(filter),
        )

        // Com Área marcada, ficam os pares cujo gasto original é daquela Área.
        assertEquals(
            listOf(cinema, ressarcimentoCinema),
            all.applyFilter(filter.toggle(ExpenseCategory.LAZER)),
        )
    }

    @Test
    fun `estado soma o filtrado e o total do mes`() {
        val state = ListUiState(
            expenses = listOf(
                expense("123.45", PaymentMethod.REVOLUT, ExpenseCategory.LAZER),
                expense("876.55", PaymentMethod.ACTIVOBANK, ExpenseCategory.OUTRO),
            ),
            filter = ExpenseFilter(categories = setOf(ExpenseCategory.LAZER)),
        )
        assertEquals(BigDecimal("1000.00"), state.total)
        assertEquals(BigDecimal("123.45"), state.filteredTotal)
        assertEquals(BigDecimal("12.3"), state.filteredPercentage)
    }

    private fun reimbursement(category: ExpenseCategory, place: String) = Expense(
        date = LocalDate.of(2026, 12, 1),
        amount = null,
        paymentMethod = null,
        category = category,
        place = place,
        description = "",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )

    private fun expense(
        amount: String?,
        paymentMethod: PaymentMethod?,
        category: ExpenseCategory,
    ) = Expense(
        date = LocalDate.of(2026, 12, 1),
        amount = amount?.let(::BigDecimal),
        paymentMethod = paymentMethod,
        category = category,
        place = "",
        description = "",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )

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
