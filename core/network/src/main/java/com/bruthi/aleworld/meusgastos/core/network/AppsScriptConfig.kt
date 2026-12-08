package com.bruthi.aleworld.meusgastos.core.network

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Endereço do Web App do Apps Script. Vale a URL informada nas Configurações do app; sem
 * ela, a do `local.properties` (lida em tempo de build, ver `core/network/build.gradle.kts`).
 * Exposto via Hilt para que outros módulos não precisem conhecer o BuildConfig de
 * `:core:network`.
 *
 * A senha não fica aqui: é configurada pelo usuário no app e guardada no Room.
 */
@Singleton
class AppsScriptConfig @Inject constructor(
    private val urlProvider: AppsScriptUrlProvider,
) {
    /** URL em uso agora (pode mudar enquanto o app roda). */
    val execUrl: String
        get() = urlProvider.customExecUrl()?.takeIf { it.isNotBlank() } ?: DEFAULT_EXEC_URL

    /** false enquanto não houver URL nem nas Configurações nem no `local.properties`. */
    val isConfigured: Boolean get() = execUrl.isNotBlank()

    companion object {
        /** URL do `local.properties` (vazia se não preenchida). */
        val DEFAULT_EXEC_URL: String = BuildConfig.APPS_SCRIPT_EXEC_URL
    }
}
