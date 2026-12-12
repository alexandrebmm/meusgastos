package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode

/** Uma variação para cada opção de tema selecionada. */
class ThemeModePreviewParameterProvider : PreviewParameterProvider<ThemeMode> {
    override val values: Sequence<ThemeMode> = ThemeMode.entries.asSequence()
}
