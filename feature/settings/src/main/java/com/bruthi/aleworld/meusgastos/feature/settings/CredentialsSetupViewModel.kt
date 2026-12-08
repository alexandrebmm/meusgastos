package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.SetupCredentialsResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Primeiro acesso: enquanto não houver senha salva no celular, mostra o popup
 * "Configurar Credenciais". Ele some sozinho quando a senha é salva (aqui ou nas
 * Configurações). Se a planilha já tiver a aba Configurações, o popup fecha, aparece o
 * aviso e só volta na próxima abertura do app (caso a senha continue sem configurar).
 */
@HiltViewModel
class CredentialsSetupViewModel @Inject constructor(
    private val credentialsRepository: CredentialsRepository,
) : ViewModel() {

    private val form = MutableStateFlow(CredentialsSetupDialogState())

    /** true depois do aviso de "já configurado": não insiste nesta abertura do app. */
    private val dismissed = MutableStateFlow(false)
    private val showAlreadyConfigured = MutableStateFlow(false)

    val uiState: StateFlow<CredentialsSetupUiState> = combine(
        credentialsRepository.credentials,
        form,
        dismissed,
        showAlreadyConfigured,
    ) { credentials, formState, isDismissed, alreadyConfigured ->
        CredentialsSetupUiState(
            setupDialog = formState.takeIf { !credentials.hasPassword && !isDismissed },
            showAlreadyConfigured = alreadyConfigured,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        // Começa sem popup para não piscar antes de o Room responder.
        initialValue = CredentialsSetupUiState(),
    )

    fun onLoginChange(value: String) {
        form.update { it.copy(login = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        form.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        form.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    /** Cria a aba Configurações na planilha e salva as credenciais no celular. */
    fun onConfirm() {
        val state = form.value
        if (!state.canConfirm) return
        form.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = credentialsRepository.setupCredentials(state.login, state.password)) {
                // O popup some sozinho: a senha salva chega pelo Flow de credenciais.
                SetupCredentialsResult.Success -> form.value = CredentialsSetupDialogState()
                SetupCredentialsResult.AlreadyConfigured -> {
                    form.value = CredentialsSetupDialogState()
                    dismissed.value = true
                    showAlreadyConfigured.value = true
                }
                is SetupCredentialsResult.Failure -> form.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    fun onAlreadyConfiguredDismiss() {
        showAlreadyConfigured.value = false
    }
}
