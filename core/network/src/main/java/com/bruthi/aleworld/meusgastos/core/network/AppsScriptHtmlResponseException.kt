package com.bruthi.aleworld.meusgastos.core.network

import java.io.IOException

/**
 * O Apps Script respondeu com uma página HTML em vez do JSON do script. Acontece quando a
 * implantação não está com acesso para "Qualquer pessoa" (o Google devolve a tela de
 * login), quando o script ainda não foi autorizado, quando a URL é de uma implantação que
 * não existe mais ou quando o script tem um erro.
 *
 * Tentar de novo não resolve: é preciso corrigir a implantação ou a URL nas Configurações.
 */
class AppsScriptHtmlResponseException(
    val httpCode: Int,
) : IOException("O Apps Script respondeu com HTML (HTTP $httpCode) em vez de JSON")
