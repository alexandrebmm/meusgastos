package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.LoginDialogState

/** Vazio ("Alterar" desativado), preenchido, enviando e falha de conexão. */
class LoginDialogStatePreviewParameterProvider : PreviewParameterProvider<LoginDialogState> {
    override val values: Sequence<LoginDialogState> = sequenceOf(
        LoginDialogState(login = ""),
        LoginDialogState(login = "alexandre"),
        LoginDialogState(login = "alexandre", isSaving = true),
        LoginDialogState(
            login = "alexandre",
            errorMessage = "Sem conexão com a planilha. Tente de novo.",
        ),
    )
}
