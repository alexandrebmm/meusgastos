package com.bruthi.aleworld.meusgastos.core.ui.theme.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/**
 * Tema claro (false) e escuro (true). Reutilizável pelos previews de telas que não têm
 * parâmetros próprios.
 */
class DarkThemePreviewParameterProvider : PreviewParameterProvider<Boolean> {
    override val values: Sequence<Boolean> = sequenceOf(false, true)
}
