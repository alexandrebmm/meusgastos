package com.bruthi.aleworld.meusgastos.core.network

/**
 * De onde vem a URL do Web App (terminada em "/exec"). Implementado em `:core:data`, que
 * guarda a URL informada nas Configurações do app.
 */
interface AppsScriptUrlProvider {

    /** URL informada pelo usuário nas Configurações, ou null se ele não informou nenhuma. */
    fun customExecUrl(): String?
}
