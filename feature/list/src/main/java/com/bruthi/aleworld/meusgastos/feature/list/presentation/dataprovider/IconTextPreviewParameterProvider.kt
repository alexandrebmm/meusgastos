package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.icon.ExpenseIcons

/** Dados de um ícone com texto. */
data class IconTextPreviewData(
    val icon: ImageVector,
    val contentDescription: String,
    val text: String,
)

/** Local, descrição e texto vazio. */
class IconTextPreviewParameterProvider : PreviewParameterProvider<IconTextPreviewData> {
    override val values: Sequence<IconTextPreviewData> = sequenceOf(
        IconTextPreviewData(Icons.Filled.LocationOn, "Local", "Padaria"),
        IconTextPreviewData(ExpenseIcons.Description, "Descrição", "Pães doces"),
        IconTextPreviewData(Icons.Filled.LocationOn, "Local", ""),
    )
}
