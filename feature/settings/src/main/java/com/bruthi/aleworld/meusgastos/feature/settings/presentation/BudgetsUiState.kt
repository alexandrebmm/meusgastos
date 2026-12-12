package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import java.math.BigDecimal
import java.time.YearMonth

/** Estado da tela "Orçamentos". */
data class BudgetsUiState(
    /** Mês cujo progresso é exibido: o atual. */
    val month: YearMonth = YearMonth.now(),
    /** Todas as Áreas, na ordem das Configurações, com o progresso das que têm orçamento. */
    val items: List<BudgetItem> = emptyList(),
    val hideAmounts: Boolean = false,
    /** Popup de editar o limite; null fechado. */
    val dialog: BudgetDialogState? = null,
    val isLoading: Boolean = true,
)

/** Uma Área e o progresso dela no mês; [progress] null sem orçamento. */
data class BudgetItem(
    val category: ExpenseCategory,
    val progress: BudgetProgress?,
)

/** Popup do limite de [category]: [amountText] como o campo de valor guarda ("400,00"). */
data class BudgetDialogState(
    val category: ExpenseCategory,
    val amountText: String,
    /** true se a Área já tinha orçamento (mostra "Remover"). */
    val hasBudget: Boolean,
) {
    val amount: BigDecimal?
        get() = amountText.replace(',', '.').toBigDecimalOrNull()?.takeIf { it > BigDecimal.ZERO }
}
