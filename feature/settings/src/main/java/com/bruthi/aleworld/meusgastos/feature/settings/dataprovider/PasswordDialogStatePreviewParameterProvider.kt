package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.PasswordDialogState

/** Vazio, senha fraca, confirmação diferente, tudo certo e senha atual incorreta. */
class PasswordDialogStatePreviewParameterProvider : PreviewParameterProvider<PasswordDialogState> {
    override val values: Sequence<PasswordDialogState> = sequenceOf(
        PasswordDialogState(),
        PasswordDialogState(
            currentPassword = "atual",
            newPassword = "fraca",
        ),
        PasswordDialogState(
            currentPassword = "atual",
            newPassword = "Nova@Senha1",
            confirmPassword = "Nova@Senha2",
        ),
        PasswordDialogState(
            currentPassword = "atual",
            newPassword = "Nova@Senha1",
            confirmPassword = "Nova@Senha1",
        ),
        PasswordDialogState(
            currentPassword = "errada",
            newPassword = "Nova@Senha1",
            confirmPassword = "Nova@Senha1",
            isCurrentPasswordWrong = true,
        ),
    )
}
