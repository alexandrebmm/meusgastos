package com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import java.math.BigDecimal

data class BudgetProgressRowPreviewData(
    val progress: BudgetProgress,
    val hideAmounts: Boolean = false,
)

/** Orçamento: tranquilo, perto do limite (86%), estourado e com valores ocultos. */
class BudgetProgressRowPreviewParameterProvider : PreviewParameterProvider<BudgetProgressRowPreviewData> {
    override val values: Sequence<BudgetProgressRowPreviewData> = sequenceOf(
        BudgetProgressRowPreviewData(BudgetProgress(DefaultCategories.LEISURE, BigDecimal("150"), BigDecimal("42.50"))),
        BudgetProgressRowPreviewData(BudgetProgress(DefaultCategories.FOOD, BigDecimal("400"), BigDecimal("344"))),
        BudgetProgressRowPreviewData(BudgetProgress(DefaultCategories.GIFT, BigDecimal("100"), BigDecimal("130"))),
        BudgetProgressRowPreviewData(
            BudgetProgress(DefaultCategories.FOOD, BigDecimal("400"), BigDecimal("344")),
            hideAmounts = true,
        ),
    )
}
