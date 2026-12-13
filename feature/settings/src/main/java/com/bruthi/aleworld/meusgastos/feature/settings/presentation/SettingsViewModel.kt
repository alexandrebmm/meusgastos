package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.model.ChangeLoginResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.ChangePasswordResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SignInResult
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.applock.UnlockAppUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.category.ObserveCategoriesUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.credentials.ChangePasswordUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.credentials.ObserveCredentialsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.credentials.UpdateLoginUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.RequestSyncUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod.ObservePaymentMethodsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveAppsScriptUrlUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveRequireBiometricsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveThemeModeUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.SetAppsScriptUrlUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.SetHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.SetRequireBiometricsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.SetThemeModeUseCase
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.feature.settings.domain.usecase.LoadAppsScriptCodeUseCase
import com.bruthi.aleworld.meusgastos.feature.settings.domain.usecase.SignInUseCase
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
    observeHideAmounts: ObserveHideAmountsUseCase,
    observeRequireBiometrics: ObserveRequireBiometricsUseCase,
    observeThemeMode: ObserveThemeModeUseCase,
    observeAppsScriptUrl: ObserveAppsScriptUrlUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setHideAmounts: SetHideAmountsUseCase,
    private val setRequireBiometrics: SetRequireBiometricsUseCase,
    private val setAppsScriptUrl: SetAppsScriptUrlUseCase,
    observeCredentials: ObserveCredentialsUseCase,
    private val updateLogin: UpdateLoginUseCase,
    private val changePassword: ChangePasswordUseCase,
    private val signIn: SignInUseCase,
    private val requestSync: RequestSyncUseCase,
    private val settingsRequests: SettingsRequests,
    private val loadAppsScriptCode: LoadAppsScriptCodeUseCase,
    observeCategories: ObserveCategoriesUseCase,
    observePaymentMethods: ObservePaymentMethodsUseCase,
    private val unlockApp: UnlockAppUseCase,
) : ViewModel() {

    private val loginDialog = MutableStateFlow<LoginDialogState?>(null)
    private val passwordDialog = MutableStateFlow<PasswordDialogState?>(null)
    private val urlDialog = MutableStateFlow<AppsScriptUrlDialogState?>(null)
    private val signInDialog = MutableStateFlow<SignInDialogState?>(null)

    /**
     * As duas listas, só para os resumos ("16 áreas", "6 formas"). A edição fica nas telas
     * próprias ([CategoriesViewModel] e [PaymentMethodsViewModel]).
     */
    private val listsState = combine(
        observeCategories(),
        observePaymentMethods(),
        ::ListsState,
    )

    /** Agrupa as listas para caber no combine principal. */
    private data class ListsState(
        val categories: List<ExpenseCategory>,
        val paymentMethods: List<PaymentMethod>,
    )

    /** Os popups e as listas juntos (o combine aceita no máximo 5 fluxos). */
    private val dialogs = combine(
        loginDialog,
        passwordDialog,
        urlDialog,
        signInDialog,
        listsState,
    ) { login, password, url, signIn, lists -> Dialogs(login, password, url, signIn, lists) }

    /** Agrupa os popups para caber no combine principal. */
    private data class Dialogs(
        val login: LoginDialogState?,
        val password: PasswordDialogState?,
        val url: AppsScriptUrlDialogState?,
        val signIn: SignInDialogState?,
        val lists: ListsState,
    )

    /** "Exibir valores" e "Biometria" juntos (o combine aceita no máximo 5 fluxos). */
    private val switches = combine(
        observeHideAmounts(),
        observeRequireBiometrics(),
        ::Pair,
    )

    val uiState: StateFlow<SettingsUiState> = combine(
        observeThemeMode(),
        observeCredentials(),
        switches,
        observeAppsScriptUrl(),
        dialogs,
    ) { themeMode, credentials, (hideAmounts, requireBiometrics), appsScriptUrl, dialogState ->
        val (login, password, url, signIn, lists) = dialogState
        SettingsUiState(
            themeMode = themeMode,
            login = credentials.login,
            hasPassword = credentials.hasPassword,
            hideAmounts = hideAmounts,
            requireBiometrics = requireBiometrics,
            appsScriptUrl = appsScriptUrl.url,
            isCustomAppsScriptUrl = appsScriptUrl.isCustom,
            loginDialog = login,
            passwordDialog = password,
            urlDialog = url,
            signInDialog = signIn,
            categories = lists.categories,
            paymentMethods = lists.paymentMethods,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun onThemeModeChanged(themeMode: ThemeMode) {
        viewModelScope.launch { setThemeMode(themeMode) }
    }

    fun onHideAmountsChanged(hide: Boolean) {
        viewModelScope.launch { setHideAmounts(hide) }
    }

    /**
     * Liga ou desliga a biometria. A tela só chama depois que o usuário se identificou;
     * por isso, ao ligar, "Listar" e "Detalhes" já ficam desbloqueadas até o app sair da
     * tela.
     */
    fun onRequireBiometricsChanged(require: Boolean) {
        if (require) unlockApp()
        viewModelScope.launch { setRequireBiometrics(require) }
    }

    init {
        // O guia do primeiro acesso pode pedir para abrir o popup da URL ao chegar aqui.
        viewModelScope.launch {
            settingsRequests.openAppsScriptUrlDialog.collect { requested ->
                if (requested) {
                    onEditUrlClick()
                    settingsRequests.consumeAppsScriptUrlDialog()
                }
            }
        }
    }

    // region URL do Apps Script

    /** Abre o popup já preenchido com a URL em uso e carrega o script para "Copiar script". */
    fun onEditUrlClick() {
        val state = uiState.value
        urlDialog.value = AppsScriptUrlDialogState(
            url = state.appsScriptUrl,
            isCustom = state.isCustomAppsScriptUrl,
        )
        viewModelScope.launch {
            val code = loadAppsScriptCode()
            urlDialog.update { it?.copy(appsScriptCode = code) }
        }
    }

    fun onUrlDialogValueChange(url: String) {
        urlDialog.update { it?.copy(url = url) }
    }

    fun onUrlDialogDismiss() {
        urlDialog.value = null
    }

    /** Salva a URL nas Configurações e sincroniza com a planilha nova. */
    fun onUrlDialogConfirm() {
        val state = urlDialog.value ?: return
        if (!state.isValid) return
        viewModelScope.launch {
            setAppsScriptUrl(state.url)
            urlDialog.value = null
            requestSync()
        }
    }

    /** "Restaurar padrão": apaga a URL das Configurações e volta a usar a do local.properties. */
    fun onUrlDialogRestoreDefault() {
        viewModelScope.launch {
            setAppsScriptUrl(null)
            urlDialog.value = null
            requestSync()
        }
    }

    // endregion

    // region Login

    /**
     * Com senha salva, abre "Alterar Login" já preenchido com o login atual. Sem senha
     * salva, abre o popup "Entrar" (ver [onSignInClick]).
     */
    fun onEditLoginClick() {
        val state = uiState.value
        if (!state.hasPassword) {
            onSignInClick()
            return
        }
        loginDialog.value = LoginDialogState(login = state.login)
    }

    fun onLoginDialogValueChange(login: String) {
        loginDialog.update { it?.copy(login = login, errorMessage = null) }
    }

    fun onLoginDialogDismiss() {
        loginDialog.value = null
    }

    /** Altera o login na planilha (A2) e no celular; só fecha o popup se der certo. */
    fun onLoginDialogConfirm() {
        val state = loginDialog.value ?: return
        if (!state.canConfirm) return
        loginDialog.update { it?.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = updateLogin(state.login)) {
                ChangeLoginResult.Success -> loginDialog.value = null
                ChangeLoginResult.WrongPassword -> loginDialog.update {
                    it?.copy(
                        isSaving = false,
                        errorMessage = uiText(R.string.settings_login_wrong_password),
                    )
                }
                is ChangeLoginResult.Failure -> loginDialog.update {
                    it?.copy(isSaving = false, errorMessage = result.error.toUiText())
                }
            }
        }
    }

    // endregion

    // region Senha

    /** Com senha salva, abre "Alterar Senha". Sem senha salva, abre o popup "Entrar". */
    fun onEditPasswordClick() {
        if (!uiState.value.hasPassword) {
            onSignInClick()
            return
        }
        passwordDialog.value = PasswordDialogState()
    }

    /** Editar a senha atual apaga o aviso de "senha atual incorreta". */
    fun onCurrentPasswordChange(value: String) {
        passwordDialog.update {
            it?.copy(currentPassword = value, isCurrentPasswordWrong = false, errorMessage = null)
        }
    }

    fun onNewPasswordChange(value: String) {
        passwordDialog.update { it?.copy(newPassword = value, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        passwordDialog.update { it?.copy(confirmPassword = value, errorMessage = null) }
    }

    fun onPasswordDialogDismiss() {
        passwordDialog.value = null
    }

    /**
     * Envia a troca para a planilha. Só fecha o popup se der certo; com a senha atual
     * recusada, marca os campos com erro; com falha de conexão, mostra a mensagem.
     */
    fun onPasswordDialogConfirm() {
        val state = passwordDialog.value ?: return
        if (!state.canConfirm) return
        passwordDialog.update { it?.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            val result = changePassword(
                currentPassword = state.currentPassword,
                newPassword = state.newPassword,
            )
            when (result) {
                ChangePasswordResult.Success -> passwordDialog.value = null
                ChangePasswordResult.WrongCurrentPassword -> passwordDialog.update {
                    it?.copy(isSaving = false, isCurrentPasswordWrong = true)
                }
                is ChangePasswordResult.Failure -> passwordDialog.update {
                    it?.copy(isSaving = false, errorMessage = result.error.toUiText())
                }
            }
        }
    }

    // endregion

    // region Entrar

    /**
     * Popup "Entrar", para quando não há senha salva no celular (ex.: a planilha já tinha
     * credenciais diferentes das digitadas no primeiro acesso). Já vem com o login salvo.
     */
    fun onSignInClick() {
        signInDialog.value = SignInDialogState(login = uiState.value.login)
    }

    fun onSignInLoginChange(value: String) {
        signInDialog.update { it?.copy(login = value, isWrongCredentials = false, errorMessage = null) }
    }

    fun onSignInPasswordChange(value: String) {
        signInDialog.update { it?.copy(password = value, isWrongCredentials = false, errorMessage = null) }
    }

    fun onSignInDialogDismiss() {
        signInDialog.value = null
    }

    /**
     * Confere login e senha com os da planilha. Se conferirem, ficam salvos no celular e o
     * popup fecha; recusados, os campos ficam com erro; com falha de conexão, mostra a
     * mensagem.
     */
    fun onSignInDialogConfirm() {
        val state = signInDialog.value ?: return
        if (!state.canConfirm) return
        signInDialog.update { it?.copy(isSigningIn = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = signIn(state.login, state.password)) {
                SignInResult.Success -> signInDialog.value = null
                SignInResult.WrongCredentials -> signInDialog.update {
                    it?.copy(isSigningIn = false, isWrongCredentials = true)
                }
                is SignInResult.Failure -> signInDialog.update {
                    it?.copy(isSigningIn = false, errorMessage = result.error.toUiText())
                }
            }
        }
    }

    // endregion
}
