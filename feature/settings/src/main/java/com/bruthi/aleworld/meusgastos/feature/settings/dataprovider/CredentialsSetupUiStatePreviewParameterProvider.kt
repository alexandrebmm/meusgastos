package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.CredentialsSetupDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.CredentialsSetupUiState

/** Popup de configuração aberto e aviso de "já configurado". */
class CredentialsSetupUiStatePreviewParameterProvider :
    PreviewParameterProvider<CredentialsSetupUiState> {
    override val values: Sequence<CredentialsSetupUiState> = sequenceOf(
        CredentialsSetupUiState(setupDialog = CredentialsSetupDialogState()),
        CredentialsSetupUiState(showAlreadyConfigured = true),
    )
}
