package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.LoginDialogState

/** Popup vazio ("Alterar" desativado) e preenchido ("Alterar" ativo). */
class LoginDialogStatePreviewParameterProvider : PreviewParameterProvider<LoginDialogState> {
    override val values: Sequence<LoginDialogState> = sequenceOf(
        LoginDialogState(login = ""),
        LoginDialogState(login = "alexandre"),
    )
}
