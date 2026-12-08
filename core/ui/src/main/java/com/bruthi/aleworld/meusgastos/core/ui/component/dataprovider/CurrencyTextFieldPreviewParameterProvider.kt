package com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

data class CurrencyTextFieldPreviewData(
    val value: String,
    val supportingText: String? = null,
    val placeholder: String? = null,
)

/**
 * Campo vazio (máscara 0,00), valores pequenos e o máximo (€ 9.999,99), com erro e vazio
 * com sugestão (placeholder).
 */
class CurrencyTextFieldPreviewParameterProvider : PreviewParameterProvider<CurrencyTextFieldPreviewData> {
    override val values: Sequence<CurrencyTextFieldPreviewData> = sequenceOf(
        CurrencyTextFieldPreviewData(value = ""),
        CurrencyTextFieldPreviewData(value = "0,01"),
        CurrencyTextFieldPreviewData(value = "13,53"),
        CurrencyTextFieldPreviewData(value = "9999,99"),
        CurrencyTextFieldPreviewData(value = "", supportingText = "Informe um valor válido"),
        CurrencyTextFieldPreviewData(value = "", placeholder = "1,50"),
    )
}
