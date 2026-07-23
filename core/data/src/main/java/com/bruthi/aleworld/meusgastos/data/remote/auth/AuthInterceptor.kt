package com.bruthi.aleworld.meusgastos.data.remote.auth

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * Anexa o access token do Google como Bearer token. Se não houver conta
 * autenticada, a requisição segue sem header e a API responde 401 - o
 * [com.bruthi.aleworld.meusgastos.data.sync.SheetsSyncWorker] trata isso como
 * falha temporária e tenta novamente depois.
 */
class AuthInterceptor @Inject constructor(
    private val tokenProvider: GoogleAuthTokenProvider,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider.getAccessTokenOrNull()
            ?: return chain.proceed(chain.request())

        val authenticatedRequest = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authenticatedRequest)
    }
}
