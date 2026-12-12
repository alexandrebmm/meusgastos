package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Estado do switch "Biometria". */
data class BiometricSettingPreviewData(
    val requireBiometrics: Boolean,
    val available: Boolean,
)

/** Desligada, ligada e sem biometria nem bloqueio de tela no celular. */
class BiometricSettingPreviewParameterProvider :
    PreviewParameterProvider<BiometricSettingPreviewData> {
    override val values: Sequence<BiometricSettingPreviewData> = sequenceOf(
        BiometricSettingPreviewData(requireBiometrics = false, available = true),
        BiometricSettingPreviewData(requireBiometrics = true, available = true),
        BiometricSettingPreviewData(requireBiometrics = false, available = false),
    )
}
