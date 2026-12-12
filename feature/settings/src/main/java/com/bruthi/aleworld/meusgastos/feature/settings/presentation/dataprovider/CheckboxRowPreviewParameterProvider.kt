package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Dados de uma linha com caixa de seleção. */
data class CheckboxRowPreviewData(
    val label: String,
    val checked: Boolean,
)

/** Marcada e desmarcada. */
class CheckboxRowPreviewParameterProvider : PreviewParameterProvider<CheckboxRowPreviewData> {
    override val values: Sequence<CheckboxRowPreviewData> = sequenceOf(
        CheckboxRowPreviewData(label = "Aceita ressarcimento", checked = true),
        CheckboxRowPreviewData(label = "Esconde o campo de ressarcimento ao adicionar", checked = false),
    )
}
