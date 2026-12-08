package com.bruthi.aleworld.meusgastos.feature.list

import com.bruthi.aleworld.meusgastos.core.model.Expense
import java.math.BigDecimal
import java.time.YearMonth

/** Estado da tela "Listar". */
data class ListUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    /** Só os meses com gastos no celular, do mais recente para o mais antigo. */
    val months: List<YearMonth> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    /** true enquanto a sincronização com a planilha está rodando. */
    val isSyncing: Boolean = false,
) {
    /** Soma dos preços do mês; linhas sem preço (ex.: ressarcimento) não contam. */
    val total: BigDecimal get() = expenses.total()
}

/**
 * Mês exibido: o escolhido pelo usuário, se ainda tiver gastos; senão o mais recente com
 * gastos; sem nenhum gasto, [currentMonth].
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
