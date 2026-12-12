package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.SpreadsheetGuideState

/** Script ainda carregando e script carregado. */
class SpreadsheetGuideStatePreviewParameterProvider :
    PreviewParameterProvider<SpreadsheetGuideState> {
    override val values: Sequence<SpreadsheetGuideState> = sequenceOf(
        SpreadsheetGuideState(appsScriptCode = null),
        SpreadsheetGuideState(appsScriptCode = "function doGet(e) { /* ... */ }"),
    )
}
