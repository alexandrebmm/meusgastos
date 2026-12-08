package com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class LabeledDropdownPreviewData(
    val options: List<String> = listOf("Alimentação", "Lazer", "Presente"),
    val selected: String? = null,
    val supportingText: String? = null,
    val containerColor: Color = Color.Unspecified,
    val contentColor: Color = Color.Unspecified,
    val maxWidth: Dp = Dp.Unspecified,
)

/**
 * Dropdown sem seleção, com erro, com seleção colorida (letra branca e preta) e com um
 * texto que não cabe na largura (deve ficar em uma linha, cortado com "…").
 */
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
        LabeledDropdownPreviewData(
            options = listOf("Padrão do sistema", "Claro", "Escuro"),
            selected = "Padrão do sistema",
            maxWidth = 160.dp,
        ),
    )
}
