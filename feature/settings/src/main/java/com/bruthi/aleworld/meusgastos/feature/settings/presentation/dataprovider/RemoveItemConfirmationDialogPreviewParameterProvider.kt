package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Dados do popup de confirmação de remoção. */
data class RemoveItemConfirmationDialogPreviewData(
    val itemLabel: String,
    val name: String,
)

/** Uma Área e um nome longo. */
class RemoveItemConfirmationDialogPreviewParameterProvider :
    PreviewParameterProvider<RemoveItemConfirmationDialogPreviewData> {
    override val values: Sequence<RemoveItemConfirmationDialogPreviewData> = sequenceOf(
        RemoveItemConfirmationDialogPreviewData(itemLabel = "Área", name = "Lazer"),
        RemoveItemConfirmationDialogPreviewData(itemLabel = "Área", name = "Material de escritório"),
    )
}
