package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Dados de um campo de senha. */
data class PasswordFieldPreviewData(
    val label: String,
    val value: String,
    val passwordVisible: Boolean = false,
    val isError: Boolean = false,
    val supportingText: String? = null,
)

/** Campo vazio, preenchido (oculto e revelado) e com erro. */
class PasswordFieldPreviewParameterProvider : PreviewParameterProvider<PasswordFieldPreviewData> {
    override val values: Sequence<PasswordFieldPreviewData> = sequenceOf(
        PasswordFieldPreviewData(label = "Senha atual", value = ""),
        PasswordFieldPreviewData(label = "Nova senha", value = "Nova@Senha1"),
        PasswordFieldPreviewData(label = "Nova senha", value = "Nova@Senha1", passwordVisible = true),
        PasswordFieldPreviewData(
            label = "Senha atual",
            value = "errada",
            isError = true,
            supportingText = "Senha atual incorreta",
        ),
    )
}
