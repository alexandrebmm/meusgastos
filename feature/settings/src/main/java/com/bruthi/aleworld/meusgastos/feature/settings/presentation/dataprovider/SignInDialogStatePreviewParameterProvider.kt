package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.SignInDialogState

/**
 * Vazio, com o login salvo, tudo preenchido, conferindo na planilha, login ou senha
 * incorretos e falha de conexão.
 */
class SignInDialogStatePreviewParameterProvider : PreviewParameterProvider<SignInDialogState> {
    override val values: Sequence<SignInDialogState> = sequenceOf(
        SignInDialogState(),
        SignInDialogState(login = "alexandre"),
        SignInDialogState(login = "alexandre", password = "Minha@Senha1"),
        SignInDialogState(login = "alexandre", password = "Minha@Senha1", isSigningIn = true),
        SignInDialogState(login = "alexandre", password = "errada", isWrongCredentials = true),
        SignInDialogState(
            login = "alexandre",
            password = "Minha@Senha1",
            errorMessage = AppError.NoConnection.toUiText(),
        ),
    )
}
