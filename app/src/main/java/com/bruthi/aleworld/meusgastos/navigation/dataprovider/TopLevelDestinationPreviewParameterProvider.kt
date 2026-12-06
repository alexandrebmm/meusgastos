package com.bruthi.aleworld.meusgastos.navigation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.navigation.TopLevelDestination

/** Um preview da barra inferior para cada aba selecionada. */
class TopLevelDestinationPreviewParameterProvider : PreviewParameterProvider<TopLevelDestination> {
    override val values: Sequence<TopLevelDestination> = TopLevelDestination.entries.asSequence()
}
