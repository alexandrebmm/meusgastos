package com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

data class CurrencyTextFieldPreviewData(
    val value: String,
    val supportingText: String? = null,
)

/** Campo de valor vazio, preenchido e com erro. */
class CurrencyTextFieldPreviewParameterProvider : PreviewParameterProvider<CurrencyTextFieldPreviewData> {
    override val values: Sequence<CurrencyTextFieldPreviewData> = sequenceOf(
        CurrencyTextFieldPreviewData(value = ""),
        CurrencyTextFieldPreviewData(value = "13,56"),
        CurrencyTextFieldPreviewData(value = "0", supportingText = "Informe um valor válido"),
    )
}
