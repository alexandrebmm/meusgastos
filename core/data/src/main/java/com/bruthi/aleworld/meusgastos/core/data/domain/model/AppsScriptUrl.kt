package com.bruthi.aleworld.meusgastos.core.data.domain.model

/**
 * URL do Web App em uso: [url] é a informada nas Configurações ou, sem ela, a do
 * `local.properties` ([isCustom] = false). Vazia se nenhuma das duas existir.
 */
data class AppsScriptUrl(
    val url: String,
    val isCustom: Boolean,
) {
    val isConfigured: Boolean get() = url.isNotBlank()
}
