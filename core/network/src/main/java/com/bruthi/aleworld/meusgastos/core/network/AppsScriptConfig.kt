package com.bruthi.aleworld.meusgastos.core.network

/**
 * Endereço do Web App do Apps Script, lido do `local.properties` em tempo de build (ver
 * `core/network/build.gradle.kts`). Exposto via Hilt para que outros módulos não precisem
 * conhecer o BuildConfig de `:core:network`.
 *
 * A senha não fica aqui: é configurada pelo usuário no app e guardada no Room.
 */
data class AppsScriptConfig(
    val execUrl: String,
) {
    /** false enquanto o `local.properties` não tiver a URL do Web App preenchida. */
    val isConfigured: Boolean get() = execUrl.isNotBlank()
}
