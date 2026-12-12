package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.ColoredListKind

/** Dados do popup de confirmação de remoção. */
data class RemoveItemConfirmationDialogPreviewData(
    val kind: ColoredListKind,
    val name: String,
)

/** Uma Área e um nome longo. */
class RemoveItemConfirmationDialogPreviewParameterProvider :
    PreviewParameterProvider<RemoveItemConfirmationDialogPreviewData> {
    override val values: Sequence<RemoveItemConfirmationDialogPreviewData> = sequenceOf(
        RemoveItemConfirmationDialogPreviewData(kind = ColoredListKind.CATEGORIES, name = "Lazer"),
        RemoveItemConfirmationDialogPreviewData(kind = ColoredListKind.CATEGORIES, name = "Material de escritório"),
    )
}
