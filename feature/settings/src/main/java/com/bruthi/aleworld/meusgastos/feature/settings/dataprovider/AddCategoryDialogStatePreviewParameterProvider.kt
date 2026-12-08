package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.feature.settings.AddCategoryDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.CATEGORY_BLACK_CONTENT

private val EXISTING_NAMES = DefaultCategories.all.map { it.name.lowercase() }.toSet()

/**
 * Popup vazio; preenchido pela paleta (letra automática); com código digitado e letra
 * preta escolhida; com código inválido; com nome repetido; com erro da planilha; salvando.
 */
class AddCategoryDialogStatePreviewParameterProvider :
    PreviewParameterProvider<AddCategoryDialogState> {
    override val values: Sequence<AddCategoryDialogState> = sequenceOf(
        AddCategoryDialogState(existingNames = EXISTING_NAMES),
        AddCategoryDialogState(
            name = "Pets",
            backgroundColor = 0xFF8E7CC3,
            hexText = "#8e7cc3",
            existingNames = EXISTING_NAMES,
        ),
        AddCategoryDialogState(
            name = "Academia",
            backgroundColor = 0xFF00BE00,
            hexText = "#00be00",
            contentColor = CATEGORY_BLACK_CONTENT,
            existingNames = EXISTING_NAMES,
        ),
        AddCategoryDialogState(
            name = "Academia",
            hexText = "#00be0",
            existingNames = EXISTING_NAMES,
        ),
        AddCategoryDialogState(
            name = "Lazer",
            backgroundColor = 0xFF00FFFF,
            hexText = "#00ffff",
            existingNames = EXISTING_NAMES,
        ),
        AddCategoryDialogState(
            name = "Pets",
            backgroundColor = 0xFF8E7CC3,
            hexText = "#8e7cc3",
            existingNames = EXISTING_NAMES,
            errorMessage = "Sem conexão com a planilha. Tente de novo.",
        ),
        AddCategoryDialogState(
            name = "Pets",
            backgroundColor = 0xFF8E7CC3,
            hexText = "#8e7cc3",
            existingNames = EXISTING_NAMES,
            isSaving = true,
        ),
    )
}
