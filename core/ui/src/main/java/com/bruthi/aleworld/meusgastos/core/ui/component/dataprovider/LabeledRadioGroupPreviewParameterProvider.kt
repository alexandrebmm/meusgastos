package com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewParameterProvider

data class LabeledRadioGroupPreviewData(
    val options: List<String> = listOf("ActivoBank", "Revolut", "Coverflex", "Thiago", "Montepio", "Dinheiro"),
    val selected: String? = null,
    val supportingText: String? = null,
    val containerColor: Color = Color.Unspecified,
    val contentColor: Color = Color.Unspecified,
)

/** Grupo sem seleção, com erro e com seleção colorida (letra preta e branca). */
class LabeledRadioGroupPreviewParameterProvider : PreviewParameterProvider<LabeledRadioGroupPreviewData> {
    override val values: Sequence<LabeledRadioGroupPreviewData> = sequenceOf(
        LabeledRadioGroupPreviewData(),
        LabeledRadioGroupPreviewData(supportingText = "Selecione a forma de pagamento"),
        LabeledRadioGroupPreviewData(
            selected = "ActivoBank",
            containerColor = Color(0xFFC9DAF8),
            contentColor = Color.Black,
        ),
        LabeledRadioGroupPreviewData(
            selected = "Coverflex",
            containerColor = Color(0xFFE06666),
            contentColor = Color.White,
        ),
    )
}
