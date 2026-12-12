package com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import java.math.BigDecimal

data class ReimbursementFieldPreviewData(
    val requiresReimbursement: Boolean,
    val person: String = "",
    val amountText: String = "",
    val expenseAmount: BigDecimal? = BigDecimal("6.50"),
    val amountError: String? = null,
)

/**
 * Desmarcado, marcado com o nome padrão (sem valor), com outro nome e valor, sem nome e com
 * valor acima do gasto.
 */
class ReimbursementFieldPreviewParameterProvider : PreviewParameterProvider<ReimbursementFieldPreviewData> {
    override val values: Sequence<ReimbursementFieldPreviewData> = sequenceOf(
        ReimbursementFieldPreviewData(requiresReimbursement = false),
        ReimbursementFieldPreviewData(requiresReimbursement = true, person = "Thiago"),
        ReimbursementFieldPreviewData(requiresReimbursement = true, person = "Maria", amountText = "2,30"),
        ReimbursementFieldPreviewData(
            requiresReimbursement = true,
            amountText = "8,00",
            amountError = "No máximo o valor do gasto (€ 6,50)",
        ),
    )
}
