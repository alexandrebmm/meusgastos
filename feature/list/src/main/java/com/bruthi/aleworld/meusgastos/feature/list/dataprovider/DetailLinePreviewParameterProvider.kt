package com.bruthi.aleworld.meusgastos.feature.list.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Dados de uma linha do popup de detalhes. */
data class DetailLinePreviewData(
    val label: String,
    val value: String,
)

/** Linha preenchida, texto longo e valor vazio. */
class DetailLinePreviewParameterProvider : PreviewParameterProvider<DetailLinePreviewData> {
    override val values: Sequence<DetailLinePreviewData> = sequenceOf(
        DetailLinePreviewData(label = "Local", value = "Padaria"),
        DetailLinePreviewData(
            label = "Descrição",
            value = "Uma descrição bem comprida para ver como o texto quebra em várias linhas",
        ),
        DetailLinePreviewData(label = "Descrição", value = ""),
    )
}
