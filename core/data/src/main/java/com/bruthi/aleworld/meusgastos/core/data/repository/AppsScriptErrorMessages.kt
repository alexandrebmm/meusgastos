package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.network.AppsScriptHtmlResponseException
import java.io.IOException

/** A planilha respondeu com uma página (login do Google, erro, URL inválida) em vez de dados. */
internal const val HTML_RESPONSE_MESSAGE =
    "A planilha respondeu com uma página em vez de dados. Verifique se a implantação do " +
        "Apps Script está com acesso para \"Qualquer pessoa\" e se a URL nas Configurações " +
        "é a da implantação atual."

/** Falha de rede de verdade (sem internet, tempo esgotado etc.). */
internal const val NO_CONNECTION_MESSAGE = "Sem conexão com a planilha. Tente de novo."

/** Qualquer outro erro inesperado ao falar com a planilha. */
internal const val UNEXPECTED_ERROR_MESSAGE = "Não foi possível falar com a planilha."

/** Mensagem para o usuário de uma exceção lançada ao chamar o Apps Script. */
internal fun Throwable.toAppsScriptErrorMessage(): String = when (this) {
    is AppsScriptHtmlResponseException -> HTML_RESPONSE_MESSAGE
    is IOException -> NO_CONNECTION_MESSAGE
    else -> UNEXPECTED_ERROR_MESSAGE
}
