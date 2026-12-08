package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.feature.settings.AddCategoryDialogState

private val EXISTING_NAMES = DefaultCategories.all.map { it.name.lowercase() }.toSet()

/** Popup vazio, preenchido, com nome repetido, com erro da planilha e salvando. */
class AddCategoryDialogStatePreviewParameterProvider :
    PreviewParameterProvider<AddCategoryDialogState> {
    override val values: Sequence<AddCategoryDialogState> = sequenceOf(
        AddCategoryDialogState(existingNames = EXISTING_NAMES),
        AddCategoryDialogState(
            name = "Pets",
            backgroundColor = 0xFF8E7CC3,
            existingNames = EXISTING_NAMES,
        ),
        AddCategoryDialogState(
            name = "Lazer",
            backgroundColor = 0xFF00FFFF,
            existingNames = EXISTING_NAMES,
        ),
        AddCategoryDialogState(
            name = "Pets",
            backgroundColor = 0xFF8E7CC3,
            existingNames = EXISTING_NAMES,
            errorMessage = "Sem conexão com a planilha. Tente de novo.",
        ),
        AddCategoryDialogState(
            name = "Pets",
            backgroundColor = 0xFF8E7CC3,
            existingNames = EXISTING_NAMES,
            isSaving = true,
        ),
    )
}
