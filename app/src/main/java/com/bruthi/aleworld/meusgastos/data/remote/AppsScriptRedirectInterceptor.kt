package com.bruthi.aleworld.meusgastos.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * URLs `.../exec` de Web Apps do Apps Script podem responder com um redirect
 * (301/302/303/307/308) para `script.googleusercontent.com`. O comportamento padrão de
 * redirect do OkHttp/HttpURLConnection rebaixa POST para GET ao seguir 301/302/303,
 * descartando o corpo da requisição - o que quebraria silenciosamente a sincronização.
 * Este interceptor reemite a requisição original (mesmo método e corpo) para a URL do
 * header `Location` em vez de deixar o redirecionamento automático fazer isso errado.
 */
class AppsScriptRedirectInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        if (response.code !in REDIRECT_CODES) return response

        val location = response.header("Location") ?: return response
        response.close()

        val redirected = request.newBuilder().url(location).build()
        return chain.proceed(redirected)
    }

    private companion object {
        val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
    }
}
