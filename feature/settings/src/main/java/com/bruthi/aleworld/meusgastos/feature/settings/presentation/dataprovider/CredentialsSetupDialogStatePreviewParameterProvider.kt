package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.CredentialsSetupDialogState

/** Vazio, senha fraca, confirmação diferente, tudo certo, enviando e falha de conexão. */
class CredentialsSetupDialogStatePreviewParameterProvider :
    PreviewParameterProvider<CredentialsSetupDialogState> {
    override val values: Sequence<CredentialsSetupDialogState> = sequenceOf(
        CredentialsSetupDialogState(),
        CredentialsSetupDialogState(login = "alexandre", password = "fraca"),
        CredentialsSetupDialogState(
            login = "alexandre",
            password = "Nova@Senha1",
            confirmPassword = "Nova@Senha2",
        ),
        CredentialsSetupDialogState(
            login = "alexandre",
            password = "Nova@Senha1",
            confirmPassword = "Nova@Senha1",
        ),
        CredentialsSetupDialogState(
            login = "alexandre",
            password = "Nova@Senha1",
            confirmPassword = "Nova@Senha1",
            isSaving = true,
        ),
        CredentialsSetupDialogState(
            login = "alexandre",
            password = "Nova@Senha1",
            confirmPassword = "Nova@Senha1",
            errorMessage = AppError.NoConnection.toUiText(),
        ),
    )
}
