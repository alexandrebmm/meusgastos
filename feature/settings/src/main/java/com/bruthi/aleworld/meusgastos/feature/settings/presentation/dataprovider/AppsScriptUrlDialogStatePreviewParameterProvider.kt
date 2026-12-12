package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.AppsScriptUrlDialogState

/**
 * Vazio (script ainda carregando), URL do local.properties (script pronto para copiar),
 * URL das Configurações (com "Restaurar padrão") e inválida.
 */
class AppsScriptUrlDialogStatePreviewParameterProvider :
    PreviewParameterProvider<AppsScriptUrlDialogState> {
    override val values: Sequence<AppsScriptUrlDialogState> = sequenceOf(
        AppsScriptUrlDialogState(),
        AppsScriptUrlDialogState(
            url = "https://script.google.com/macros/s/AKfycbPadrao/exec",
            appsScriptCode = "function doGet(e) {}",
        ),
        AppsScriptUrlDialogState(
            url = "https://script.google.com/macros/s/AKfycbMinhaPlanilha/exec",
            isCustom = true,
        ),
        AppsScriptUrlDialogState(url = "script.google.com/macros/s/AKfycb"),
    )
}
