package com.bruthi.aleworld.meusgastos.feature.settings

import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import com.bruthi.aleworld.meusgastos.data.remote.auth.GoogleAuthTokenProvider
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.ApiException
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Controla a conexão com o Google usada pelo [com.bruthi.aleworld.meusgastos.data.sync.SheetsSyncWorker]
 * para autenticar as chamadas à Sheets API. Sem uma conta conectada aqui, a sincronização
 * falha com 401 - ver [GoogleAuthTokenProvider].
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val tokenProvider: GoogleAuthTokenProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        refreshSignedInState()
    }

    fun signInIntent(): Intent = tokenProvider.signInClient().signInIntent

    fun onSignInResult(data: Intent?) {
        try {
            GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException::class.java)
            refreshSignedInState()
        } catch (e: ApiException) {
            val reason = GoogleSignInStatusCodes.getStatusCodeString(e.statusCode)
            Log.e(TAG, "Sign-in falhou: $reason (código ${e.statusCode})", e)
            _uiState.update {
                it.copy(errorMessage = "Falha ao conectar: $reason (código ${e.statusCode})")
            }
        }
    }

    fun onSignOutClicked() {
        _uiState.update { it.copy(isProcessing = true) }
        tokenProvider.signOut { refreshSignedInState() }
    }

    private fun refreshSignedInState() {
        _uiState.update {
            SettingsUiState(signedInEmail = tokenProvider.getSignedInAccount()?.email)
        }
    }

    private companion object {
        const val TAG = "SettingsViewModel"
    }
}
