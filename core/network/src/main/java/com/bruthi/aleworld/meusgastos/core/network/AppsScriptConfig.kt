package com.bruthi.aleworld.meusgastos.core.network

/**
 * Endereço e segredo do Web App do Apps Script, lidos do `local.properties` em tempo de
 * build (ver `core/network/build.gradle.kts`). Exposto via Hilt para que outros módulos
 * não precisem conhecer o BuildConfig de `:core:network`.
 *
 * [sharedSecret] é só a senha inicial: vale enquanto nenhuma senha tiver sido salva nas
 * Configurações do app. As requisições usam sempre a senha guardada no Room.
 */
data class AppsScriptConfig(
    val execUrl: String,
    val sharedSecret: String,
) {
    /** false enquanto o `local.properties` não tiver a URL do Web App preenchida. */
    val isConfigured: Boolean get() = execUrl.isNotBlank()
}
