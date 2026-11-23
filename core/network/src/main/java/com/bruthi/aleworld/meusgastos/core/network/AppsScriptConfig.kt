package com.bruthi.aleworld.meusgastos.core.network

/**
 * Endereço e segredo do Web App do Apps Script, lidos do `local.properties` em tempo de
 * build (ver `core/network/build.gradle.kts`). Exposto via Hilt para que outros módulos
 * não precisem conhecer o BuildConfig de `:core:network`.
 */
data class AppsScriptConfig(
    val execUrl: String,
    val sharedSecret: String,
) {
    /** false enquanto o `local.properties` não tiver URL e segredo preenchidos. */
    val isConfigured: Boolean get() = execUrl.isNotBlank() && sharedSecret.isNotBlank()
}
