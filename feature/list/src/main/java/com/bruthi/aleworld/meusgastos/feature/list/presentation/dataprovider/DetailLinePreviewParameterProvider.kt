package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors
import com.bruthi.aleworld.meusgastos.core.ui.color.colors

/**
 * Dados de uma linha do popup de detalhes. Com [colors], o valor aparece como etiqueta
 * colorida (Forma/Área); sem, como texto.
 */
data class DetailLinePreviewData(
    val label: String,
    val value: String,
    val colors: FieldColors? = null,
)

/** Linha preenchida, texto longo, valor vazio e as etiquetas de Forma e Área. */
class DetailLinePreviewParameterProvider : PreviewParameterProvider<DetailLinePreviewData> {
    override val values: Sequence<DetailLinePreviewData> = sequenceOf(
        DetailLinePreviewData(label = "Local", value = "Padaria"),
        DetailLinePreviewData(
            label = "Descrição",
            value = "Uma descrição bem comprida para ver como o texto quebra em várias linhas",
        ),
        DetailLinePreviewData(label = "Descrição", value = ""),
        DetailLinePreviewData(
            label = "Forma",
            value = DefaultPaymentMethods.ACTIVOBANK.label,
            colors = DefaultPaymentMethods.ACTIVOBANK.colors(),
        ),
        DetailLinePreviewData(
            label = "Área",
            value = DefaultCategories.GIFT.label,
            colors = DefaultCategories.GIFT.colors(),
        ),
    )
}
