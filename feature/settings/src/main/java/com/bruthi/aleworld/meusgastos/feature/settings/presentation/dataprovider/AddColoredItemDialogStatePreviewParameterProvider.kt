package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.AddColoredItemDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.BLACK_CONTENT_COLOR

private val CATEGORY_NAMES = DefaultCategories.all.map { it.name.lowercase() }.toSet()
private val PAYMENT_METHOD_NAMES = DefaultPaymentMethods.all.map { it.name.lowercase() }.toSet()

/**
 * Áreas: vazio; preenchido pela paleta (letra automática); com código digitado e letra
 * preta; com código inválido; com nome repetido; com erro da planilha; salvando. Formas:
 * vazio e preenchido com as regras de ressarcimento.
 */
class AddColoredItemDialogStatePreviewParameterProvider :
    PreviewParameterProvider<AddColoredItemDialogState> {
    override val values: Sequence<AddColoredItemDialogState> = sequenceOf(
        AddColoredItemDialogState(existingNames = CATEGORY_NAMES),
        AddColoredItemDialogState(
            name = "Pets",
            backgroundColor = 0xFF8E7CC3,
            hexText = "#8e7cc3",
            existingNames = CATEGORY_NAMES,
        ),
        AddColoredItemDialogState(
            name = "Academia",
            backgroundColor = 0xFF00BE00,
            hexText = "#00be00",
            contentColor = BLACK_CONTENT_COLOR,
            existingNames = CATEGORY_NAMES,
        ),
        AddColoredItemDialogState(name = "Academia", hexText = "#00be0", existingNames = CATEGORY_NAMES),
        AddColoredItemDialogState(
            name = "Lazer",
            backgroundColor = 0xFF00FFFF,
            hexText = "#00ffff",
            existingNames = CATEGORY_NAMES,
        ),
        AddColoredItemDialogState(
            name = "Pets",
            backgroundColor = 0xFF8E7CC3,
            hexText = "#8e7cc3",
            existingNames = CATEGORY_NAMES,
            errorMessage = AppError.NoConnection.toUiText(),
        ),
        AddColoredItemDialogState(
            name = "Pets",
            backgroundColor = 0xFF8E7CC3,
            hexText = "#8e7cc3",
            existingNames = CATEGORY_NAMES,
            isSaving = true,
        ),
        AddColoredItemDialogState(existingNames = PAYMENT_METHOD_NAMES, showsReimbursementOptions = true),
        AddColoredItemDialogState(
            name = "Wise",
            backgroundColor = 0xFF9FC5E8,
            hexText = "#9fc5e8",
            existingNames = PAYMENT_METHOD_NAMES,
            showsReimbursementOptions = true,
            acceptsReimbursement = true,
        ),
    )
}
