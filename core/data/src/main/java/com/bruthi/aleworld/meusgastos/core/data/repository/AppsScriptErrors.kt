package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.model.AppErrorException
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptHtmlResponseException
import java.io.IOException

/** Motivo, para o usuário, de uma exceção lançada ao chamar o Apps Script. */
internal fun Throwable.toAppsScriptError(): AppError = when (this) {
    is AppErrorException -> error
    is AppsScriptHtmlResponseException -> AppError.HtmlResponse
    is IOException -> AppError.NoConnection
    else -> AppError.Unexpected
}
