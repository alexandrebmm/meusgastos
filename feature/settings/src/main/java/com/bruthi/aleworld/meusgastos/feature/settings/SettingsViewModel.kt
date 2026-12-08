package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.repository.ChangeLoginResult
import com.bruthi.aleworld.meusgastos.core.data.repository.ChangePasswordResult
import com.bruthi.aleworld.meusgastos.core.data.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val credentialsRepository: CredentialsRepository,
) : ViewModel() {

    private val loginDialog = MutableStateFlow<LoginDialogState?>(null)
    private val passwordDialog = MutableStateFlow<PasswordDialogState?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        userPreferencesRepository.themeMode,
        credentialsRepository.credentials,
        loginDialog,
        passwordDialog,
        userPreferencesRepository.hideAmounts,
    ) { themeMode, credentials, loginDialogState, passwordDialogState, hideAmounts ->
        SettingsUiState(
            themeMode = themeMode,
            login = credentials.login,
            hasPassword = credentials.hasPassword,
            hideAmounts = hideAmounts,
            loginDialog = loginDialogState,
            passwordDialog = passwordDialogState,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun onThemeModeChanged(themeMode: ThemeMode) {
        viewModelScope.launch { userPreferencesRepository.setThemeMode(themeMode) }
    }

    fun onHideAmountsChanged(hide: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setHideAmounts(hide) }
    }

    // region Login

    /** Abre o popup já preenchido com o login atual. */
    fun onEditLoginClick() {
        loginDialog.value = LoginDialogState(login = uiState.value.login)
    }

    fun onLoginDialogValueChange(login: String) {
        loginDialog.update { it?.copy(login = login, errorMessage = null) }
    }

    fun onLoginDialogDismiss() {
        loginDialog.value = null
    }

    /** Altera o login na planilha (B2) e no celular; só fecha o popup se der certo. */
    fun onLoginDialogConfirm() {
        val state = loginDialog.value ?: return
        if (!state.canConfirm) return
        loginDialog.update { it?.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = credentialsRepository.updateLogin(state.login)) {
                ChangeLoginResult.Success -> loginDialog.value = null
                ChangeLoginResult.WrongPassword -> loginDialog.update {
                    it?.copy(
                        isSaving = false,
                        errorMessage = "A senha salva no app não confere com a da planilha. " +
                            "Atualize a senha antes de alterar o login.",
                    )
                }
                is ChangeLoginResult.Failure -> loginDialog.update {
                    it?.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    // endregion

    // region Senha

    /** Sem senha salva no celular, o popup abre sem o campo "Senha atual". */
    fun onEditPasswordClick() {
        passwordDialog.value = PasswordDialogState(
            requiresCurrentPassword = uiState.value.hasPassword,
        )
    }

    /** Editar a senha atual apaga o aviso de "senha atual incorreta". */
    fun onCurrentPasswordChange(value: String) {
        passwordDialog.update {
            it?.copy(currentPassword = value, isCurrentPasswordWrong = false, errorMessage = null)
        }
    }

    /** Sem senha atual, a senha conferida é a digitada: editá-la apaga o aviso. */
    fun onNewPasswordChange(value: String) {
        passwordDialog.update {
            it?.copy(
                newPassword = value,
                errorMessage = null,
                isCurrentPasswordWrong = it.isCurrentPasswordWrong && it.requiresCurrentPassword,
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        passwordDialog.update {
            it?.copy(
                confirmPassword = value,
                errorMessage = null,
                isCurrentPasswordWrong = it.isCurrentPasswordWrong && it.requiresCurrentPassword,
            )
        }
    }

    fun onPasswordDialogDismiss() {
        passwordDialog.value = null
    }

    /**
     * Com senha atual: envia a troca para a planilha. Sem senha atual: confere a senha
     * digitada com a da planilha e salva no celular. Só fecha o popup se der certo; com a
     * senha recusada, marca os campos com erro; com falha de conexão, mostra a mensagem.
     */
    fun onPasswordDialogConfirm() {
        val state = passwordDialog.value ?: return
        if (!state.canConfirm) return
        passwordDialog.update { it?.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            val result = if (state.requiresCurrentPassword) {
                credentialsRepository.changePassword(
                    currentPassword = state.currentPassword,
                    newPassword = state.newPassword,
                )
            } else {
                credentialsRepository.useExistingPassword(state.newPassword)
            }
            when (result) {
                ChangePasswordResult.Success -> passwordDialog.value = null
                ChangePasswordResult.WrongCurrentPassword -> passwordDialog.update {
                    it?.copy(isSaving = false, isCurrentPasswordWrong = true)
                }
                is ChangePasswordResult.Failure -> passwordDialog.update {
                    it?.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    // endregion
}
