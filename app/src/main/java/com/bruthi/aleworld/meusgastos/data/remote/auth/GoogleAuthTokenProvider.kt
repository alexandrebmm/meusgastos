package com.bruthi.aleworld.meusgastos.data.remote.auth

import android.content.Context
import android.util.Log
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Obtém o access token do Google usado para chamar a Sheets API, a partir da
 * conta já autenticada no dispositivo. Não há tela de login dedicada nesta
 * versão: o sign-in é feito sob demanda (ver [signInClient]) quando a
 * sincronização falhar por falta de conta/permissão.
 */
@Singleton
class GoogleAuthTokenProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    fun getSignedInAccount(): GoogleSignInAccount? = GoogleSignIn.getLastSignedInAccount(context)

    fun signInClient(): GoogleSignInClient {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(SPREADSHEETS_SCOPE))
            .build()
        return GoogleSignIn.getClient(context, options)
    }

    /**
     * Chamada bloqueante (rede) - só deve ser usada fora da main thread
     * (interceptor do OkHttp e Worker já rodam em background). Retorna null
     * se não houver conta autenticada ou se a permissão do escopo ainda não
     * tiver sido concedida.
     */
    fun getAccessTokenOrNull(): String? {
        val account = getSignedInAccount()?.account ?: return null
        return try {
            GoogleAuthUtil.getToken(context, account, "oauth2:$SPREADSHEETS_SCOPE")
        } catch (e: Exception) {
            Log.w(TAG, "Não foi possível obter access token do Google", e)
            null
        }
    }

    companion object {
        const val SPREADSHEETS_SCOPE = "https://www.googleapis.com/auth/spreadsheets"
        private const val TAG = "GoogleAuthTokenProvider"
    }
}
