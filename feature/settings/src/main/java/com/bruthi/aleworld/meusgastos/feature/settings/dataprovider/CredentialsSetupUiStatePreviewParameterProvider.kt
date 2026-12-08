package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.CredentialsSetupDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.CredentialsSetupUiState
import com.bruthi.aleworld.meusgastos.feature.settings.SpreadsheetGuideState

/** Guia "Configurar planilha", popup de configuração aberto e aviso de "já configurado". */
class CredentialsSetupUiStatePreviewParameterProvider :
    PreviewParameterProvider<CredentialsSetupUiState> {
    override val values: Sequence<CredentialsSetupUiState> = sequenceOf(
        CredentialsSetupUiState(
            spreadsheetGuide = SpreadsheetGuideState(appsScriptCode = "function doGet(e) {}"),
        ),
        CredentialsSetupUiState(setupDialog = CredentialsSetupDialogState()),
        CredentialsSetupUiState(showAlreadyConfigured = true),
    )
}
