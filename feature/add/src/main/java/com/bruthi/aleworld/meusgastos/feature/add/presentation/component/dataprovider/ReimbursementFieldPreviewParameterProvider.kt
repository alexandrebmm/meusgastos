package com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

data class ReimbursementFieldPreviewData(
    val requiresReimbursement: Boolean,
    val person: String = "",
)

/** Desmarcado, marcado com o nome padrão, com outro nome e sem nome. */
class ReimbursementFieldPreviewParameterProvider : PreviewParameterProvider<ReimbursementFieldPreviewData> {
    override val values: Sequence<ReimbursementFieldPreviewData> = sequenceOf(
        ReimbursementFieldPreviewData(requiresReimbursement = false),
        ReimbursementFieldPreviewData(requiresReimbursement = true, person = "Thiago"),
        ReimbursementFieldPreviewData(requiresReimbursement = true, person = "Maria"),
        ReimbursementFieldPreviewData(requiresReimbursement = true),
    )
}
