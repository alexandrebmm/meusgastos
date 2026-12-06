package com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewParameterProvider

data class LabeledDropdownPreviewData(
    val options: List<String> = listOf("Alimentação", "Lazer", "Presente"),
    val selected: String? = null,
    val supportingText: String? = null,
    val containerColor: Color = Color.Unspecified,
    val contentColor: Color = Color.Unspecified,
)

/** Dropdown sem seleção, com erro e com seleção colorida (letra branca e preta). */
class LabeledDropdownPreviewParameterProvider : PreviewParameterProvider<LabeledDropdownPreviewData> {
    override val values: Sequence<LabeledDropdownPreviewData> = sequenceOf(
        LabeledDropdownPreviewData(),
        LabeledDropdownPreviewData(supportingText = "Selecione a área"),
        LabeledDropdownPreviewData(
            selected = "Alimentação",
            containerColor = Color(0xFF3D85C6),
            contentColor = Color.White,
        ),
        LabeledDropdownPreviewData(
            selected = "Presente",
            containerColor = Color(0xFF00FFFF),
            contentColor = Color.Black,
        ),
    )
}
