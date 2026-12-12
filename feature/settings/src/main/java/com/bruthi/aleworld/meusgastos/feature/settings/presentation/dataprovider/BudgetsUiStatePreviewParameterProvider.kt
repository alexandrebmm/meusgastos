package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.BudgetDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.BudgetItem
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.BudgetsUiState
import java.math.BigDecimal
import java.time.YearMonth

/** Orçamentos: alguns definidos (normal, perto do limite e estourado) e o popup aberto. */
class BudgetsUiStatePreviewParameterProvider : PreviewParameterProvider<BudgetsUiState> {
    private val items = DefaultCategories.all.map { category ->
        val progress = when (category) {
            DefaultCategories.FOOD -> BudgetProgress(category, BigDecimal("400"), BigDecimal("344"))
            DefaultCategories.LEISURE -> BudgetProgress(category, BigDecimal("150"), BigDecimal("42.50"))
            DefaultCategories.GIFT -> BudgetProgress(category, BigDecimal("100"), BigDecimal("130"))
            else -> null
        }
        BudgetItem(category, progress)
    }

    override val values: Sequence<BudgetsUiState> = sequenceOf(
        BudgetsUiState(month = YearMonth.of(2026, 12), items = items, isLoading = false),
        BudgetsUiState(
            month = YearMonth.of(2026, 12),
            items = items,
            isLoading = false,
            dialog = BudgetDialogState(DefaultCategories.FOOD, "400,00", hasBudget = true),
        ),
    )
}
