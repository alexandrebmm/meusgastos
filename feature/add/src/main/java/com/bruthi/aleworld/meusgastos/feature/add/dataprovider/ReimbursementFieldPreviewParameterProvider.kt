package com.bruthi.aleworld.meusgastos.feature.add.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

data class ReimbursementFieldPreviewData(
    val requiresReimbursement: Boolean,
    val person: String = "",
)

/** Desmarcado, marcado sem nome e marcado com nome. */
class ReimbursementFieldPreviewParameterProvider : PreviewParameterProvider<ReimbursementFieldPreviewData> {
    override val values: Sequence<ReimbursementFieldPreviewData> = sequenceOf(
        ReimbursementFieldPreviewData(requiresReimbursement = false),
        ReimbursementFieldPreviewData(requiresReimbursement = true),
        ReimbursementFieldPreviewData(requiresReimbursement = true, person = "Maria"),
    )
}
