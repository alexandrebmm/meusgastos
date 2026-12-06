package com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Nomes de tela exibidos no preview da ComingSoonScreen. */
class ComingSoonScreenPreviewParameterProvider : PreviewParameterProvider<String> {
    override val values: Sequence<String> = sequenceOf("Listar", "Detalhes", "Configurações")
}
