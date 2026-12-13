package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SetupCredentialsResult
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.credentials.ObserveCredentialsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.credentials.SetupCredentialsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveAppsScriptUrlUseCase
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.feature.settings.domain.usecase.LoadAppsScriptCodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Primeiro acesso: enquanto não houver senha salva no celular, mostra o popup
 * "Configurar Credenciais". Ele some sozinho quando a senha é salva (aqui ou nas
 * Configurações). Se a planilha já tiver a aba Configurações com o mesmo login e senha
 * digitados, as credenciais são salvas e o app dá as boas-vindas ([CredentialsSetupEvent]).
 * Com credenciais diferentes, o popup fecha, aparece o aviso para entrar pela tela de
 * Configurações e só volta na próxima abertura do app (caso a senha continue sem configurar).
 */
@HiltViewModel
class CredentialsSetupViewModel @Inject constructor(
    observeCredentials: ObserveCredentialsUseCase,
    private val setupCredentials: SetupCredentialsUseCase,
    observeAppsScriptUrl: ObserveAppsScriptUrlUseCase,
    private val settingsRequests: SettingsRequests,
    private val loadAppsScriptCode: LoadAppsScriptCodeUseCase,
) : ViewModel() {

    private val form = MutableStateFlow(CredentialsSetupDialogState())

    /** true depois do aviso de "já configurado": não insiste nesta abertura do app. */
    private val dismissed = MutableStateFlow(false)
    private val showAlreadyConfigured = MutableStateFlow(false)

    /** true depois de "Depois" ou "Já tenho a URL" no guia: não insiste nesta abertura. */
    private val guideDismissed = MutableStateFlow(false)

    private val _events = Channel<CredentialsSetupEvent>(Channel.BUFFERED)

    /** Avisos de uma vez só (o Toast de boas-vindas). */
    val events: Flow<CredentialsSetupEvent> = _events.receiveAsFlow()

    /** Conteúdo do Code.gs (asset), lido uma vez. */
    private val appsScriptCode = MutableStateFlow<String?>(null)

    /** Sinalizadores juntos (o combine aceita no máximo 5 fluxos). */
    private val flags = combine(dismissed, showAlreadyConfigured, guideDismissed, ::Triple)

    /**
     * Ordem do primeiro acesso:
     * 1. sem URL do Apps Script (nem nas Configurações nem no local.properties): guia
     *    "Configurar planilha", que copia o script e leva às Configurações para colar a URL;
     * 2. com a URL e sem senha: popup "Configurar Credenciais".
     */
    val uiState: StateFlow<CredentialsSetupUiState> = combine(
        observeCredentials(),
        form,
        flags,
        observeAppsScriptUrl(),
        appsScriptCode,
    ) { credentials, formState, (isDismissed, alreadyConfigured, isGuideDismissed), appsScriptUrl, code ->
        val needsGuide = !appsScriptUrl.isConfigured && !isGuideDismissed
        val needsSetup = !credentials.hasPassword && !isDismissed && appsScriptUrl.isConfigured
        CredentialsSetupUiState(
            spreadsheetGuide = SpreadsheetGuideState(appsScriptCode = code).takeIf { needsGuide },
            setupDialog = formState.takeIf { needsSetup },
            showAlreadyConfigured = alreadyConfigured,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        // Começa sem popup para não piscar antes de o Room responder.
        initialValue = CredentialsSetupUiState(),
    )

    init {
        viewModelScope.launch { appsScriptCode.value = loadAppsScriptCode() }
    }

    /** "Já tenho a URL": fecha o guia e pede às Configurações o popup da URL. */
    fun onGuideOpenUrlSettings() {
        guideDismissed.value = true
        settingsRequests.requestAppsScriptUrlDialog()
    }

    /** "Depois": fecha o guia nesta abertura do app. */
    fun onGuideDismiss() {
        guideDismissed.value = true
    }

    fun onLoginChange(value: String) {
        form.update { it.copy(login = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        form.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        form.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    /**
     * Cria a aba Configurações na planilha e salva as credenciais no celular. Se a aba já
     * existir, a planilha confere se login e senha são os mesmos (ver [SetupCredentialsResult]).
     */
    fun onConfirm() {
        val state = form.value
        if (!state.canConfirm) return
        form.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = setupCredentials(state.login, state.password)) {
                // O popup some sozinho: a senha salva chega pelo Flow de credenciais.
                SetupCredentialsResult.Success -> form.value = CredentialsSetupDialogState()
                // Eram as credenciais que já estavam na planilha: salvas, segue o fluxo normal.
                SetupCredentialsResult.SignedIn -> {
                    form.value = CredentialsSetupDialogState()
                    _events.send(CredentialsSetupEvent.Welcome(state.login.trim()))
                }
                SetupCredentialsResult.AlreadyConfigured -> {
                    form.value = CredentialsSetupDialogState()
                    dismissed.value = true
                    showAlreadyConfigured.value = true
                }
                is SetupCredentialsResult.Failure -> form.update {
                    it.copy(isSaving = false, errorMessage = result.error.toUiText())
                }
            }
        }
    }

    fun onAlreadyConfiguredDismiss() {
        showAlreadyConfigured.value = false
    }
}
