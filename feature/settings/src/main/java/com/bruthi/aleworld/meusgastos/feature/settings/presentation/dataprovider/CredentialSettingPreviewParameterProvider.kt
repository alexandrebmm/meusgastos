package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Dados de uma linha de credencial (título e valor exibido). */
data class CredentialSettingPreviewData(
    val label: String,
    val value: String,
)

/** Login definido, login não definido, login comprido (reticências) e senha mascarada. */
class CredentialSettingPreviewParameterProvider :
    PreviewParameterProvider<CredentialSettingPreviewData> {
    override val values: Sequence<CredentialSettingPreviewData> = sequenceOf(
        CredentialSettingPreviewData(label = "Login", value = "alexandre"),
        CredentialSettingPreviewData(label = "Login", value = "Não definido"),
        CredentialSettingPreviewData(label = "Login", value = "um.login.muito.comprido.para.caber"),
        CredentialSettingPreviewData(label = "Senha", value = "••••••••"),
    )
}
