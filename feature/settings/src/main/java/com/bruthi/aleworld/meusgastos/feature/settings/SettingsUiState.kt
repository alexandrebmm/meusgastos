package com.bruthi.aleworld.meusgastos.feature.settings

data class SettingsUiState(
    val signedInEmail: String? = null,
    val isProcessing: Boolean = false,
    val errorMessage: String? = null,
) {
    val isSignedIn: Boolean
        get() = signedInEmail != null
}
