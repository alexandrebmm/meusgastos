package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.PasswordDialogState

/**
 * Vazio, senha fraca, confirmação diferente, tudo certo, senha atual incorreta,
 * enviando para a planilha e falha de conexão.
 */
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
        PasswordDialogState(
            currentPassword = "atual",
            newPassword = "Nova@Senha1",
            confirmPassword = "Nova@Senha1",
            isSaving = true,
        ),
        PasswordDialogState(
            currentPassword = "atual",
            newPassword = "Nova@Senha1",
            confirmPassword = "Nova@Senha1",
            errorMessage = AppError.NoConnection.toUiText(),
        ),
    )
}
