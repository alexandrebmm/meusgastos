package com.bruthi.aleworld.meusgastos.feature.list.presentation

import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncStatus
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.ExpenseFilter
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.applyFilter
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth

/** Estado da tela "Listar". */
data class ListUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    /**
     * Meses do menu, do mais recente para o mais antigo: os com gastos no celular e as abas
     * da planilha que ainda não foram baixadas.
     */
    val months: List<YearMonth> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    /** true enquanto a sincronização com a planilha está rodando. */
    val isSyncing: Boolean = false,
    /** Gastos esperando envio e falhas da sincronização (aviso acima da lista). */
    val syncStatus: SyncStatus = SyncStatus(),
    /** Filtro aplicado à lista. */
    val filter: ExpenseFilter = ExpenseFilter(),
    /** Rascunho do popup de filtro; null com o popup fechado. */
    val filterDialog: ExpenseFilter? = null,
    /** Popup de detalhes do gasto tocado; null com o popup fechado. */
    val detail: ExpenseDetailState? = null,
    /** "Ocultar valores" (Configurações): valores exibidos como "€ •,••". */
    val hideAmounts: Boolean = false,
    /** Áreas do usuário (Configurações): as opções de Área do filtro. */
    val categories: List<ExpenseCategory> = emptyList(),
    /** Formas do usuário (Configurações): as opções de Forma do filtro e do ressarcimento. */
    val paymentMethods: List<PaymentMethod> = emptyList(),
) {
    /** Gastos exibidos: os do mês que passam pelo [filter]. */
    val visibleExpenses: List<Expense> get() = expenses.applyFilter(filter)

    /** Soma dos preços do mês inteiro (sem filtro); linhas sem preço não contam. */
    val total: BigDecimal get() = expenses.total()

    /** Soma dos preços dos gastos exibidos. */
    val filteredTotal: BigDecimal get() = visibleExpenses.total()

    /**
     * Quanto [filteredTotal] representa de [total], em %, com uma casa decimal. Null se o
     * total do mês for zero.
     */
    val filteredPercentage: BigDecimal? get() = percentageOf(filteredTotal, total)
}

/** [part] em % de [whole], com uma casa decimal; null se [whole] for zero. */
fun percentageOf(part: BigDecimal, whole: BigDecimal): BigDecimal? =
    if (whole.signum() == 0) {
        null
    } else {
        part.multiply(BigDecimal(100)).divide(whole, 1, RoundingMode.HALF_UP)
    }

/**
 * Mês exibido: o escolhido pelo usuário, se ainda estiver no menu; senão o mais recente
 * do menu; com o menu vazio, [currentMonth].
 */
fun resolveSelectedMonth(
    userSelection: YearMonth?,
    monthsWithExpenses: List<YearMonth>,
    currentMonth: YearMonth = YearMonth.now(),
): YearMonth =
    userSelection?.takeIf { it in monthsWithExpenses }
        ?: monthsWithExpenses.firstOrNull()
        ?: currentMonth

/** Soma dos preços, ignorando os gastos sem preço. */
fun List<Expense>.total(): BigDecimal =
    mapNotNull { it.amount }.fold(BigDecimal.ZERO, BigDecimal::add)
