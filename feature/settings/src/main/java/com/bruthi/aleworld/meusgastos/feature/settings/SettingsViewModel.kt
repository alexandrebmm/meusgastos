package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.repository.CategoryRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.ChangeLoginResult
import com.bruthi.aleworld.meusgastos.core.data.repository.ChangePasswordResult
import com.bruthi.aleworld.meusgastos.core.data.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.PaymentMethodRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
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
    private val expenseRepository: ExpenseRepository,
    private val settingsRequests: SettingsRequests,
    private val appsScriptCodeLoader: AppsScriptCodeLoader,
    private val categoryRepository: CategoryRepository,
    private val paymentMethodRepository: PaymentMethodRepository,
) : ViewModel() {

    private val loginDialog = MutableStateFlow<LoginDialogState?>(null)
    private val passwordDialog = MutableStateFlow<PasswordDialogState?>(null)
    private val urlDialog = MutableStateFlow<AppsScriptUrlDialogState?>(null)

    /** Popups "Áreas" e "Nova Área". */
    private val categoryEditor = ColoredListEditor(
        scope = viewModelScope,
        itemLabel = "Área",
        showsReimbursementOptions = false,
        currentNames = { uiState.value.categories.map { it.name } },
        add = { state ->
            categoryRepository.addCategory(
                name = state.name.trim(),
                backgroundColor = state.backgroundColor ?: 0L,
                contentColor = state.effectiveContentColor ?: 0L,
            )
        },
        remove = categoryRepository::removeCategory,
    )

    /** Popups "Formas" e "Nova Forma". */
    private val paymentMethodEditor = ColoredListEditor(
        scope = viewModelScope,
        itemLabel = "Forma",
        showsReimbursementOptions = true,
        currentNames = { uiState.value.paymentMethods.map { it.name } },
        add = { state ->
            paymentMethodRepository.addPaymentMethod(
                PaymentMethod(
                    name = state.name.trim(),
                    backgroundColor = state.backgroundColor ?: 0L,
                    contentColor = state.effectiveContentColor ?: 0L,
                    acceptsReimbursement = state.acceptsReimbursement,
                    hidesReimbursement = state.hidesReimbursement,
                ),
            )
        },
        remove = paymentMethodRepository::removePaymentMethod,
    )

    /** Ações dos popups de Áreas, para a tela. */
    val categoryActions: ColoredListActions get() = categoryEditor.actions

    /** Ações dos popups de Formas, para a tela. */
    val paymentMethodActions: ColoredListActions get() = paymentMethodEditor.actions

    /** As duas listas e os seus popups juntos. */
    private val listsState = combine(
        categoryRepository.observeCategories(),
        categoryEditor.dialogs,
        paymentMethodRepository.observePaymentMethods(),
        paymentMethodEditor.dialogs,
    ) { categories, categoryDialogs, paymentMethods, paymentMethodDialogs ->
        ListsState(categories, categoryDialogs, paymentMethods, paymentMethodDialogs)
    }

    /** Agrupa as listas para caber no combine principal. */
    private data class ListsState(
        val categories: List<ExpenseCategory>,
        val categoryDialogs: Pair<ColoredItemsDialogState?, AddColoredItemDialogState?>,
        val paymentMethods: List<PaymentMethod>,
        val paymentMethodDialogs: Pair<ColoredItemsDialogState?, AddColoredItemDialogState?>,
    )

    /** Os popups e as listas juntos (o combine aceita no máximo 5 fluxos). */
    private val dialogs = combine(
        loginDialog,
        passwordDialog,
        urlDialog,
        listsState,
    ) { login, password, url, lists -> Dialogs(login, password, url, lists) }

    /** Agrupa os popups para caber no combine principal. */
    private data class Dialogs(
        val login: LoginDialogState?,
        val password: PasswordDialogState?,
        val url: AppsScriptUrlDialogState?,
        val lists: ListsState,
    )

    val uiState: StateFlow<SettingsUiState> = combine(
        userPreferencesRepository.themeMode,
        credentialsRepository.credentials,
        userPreferencesRepository.hideAmounts,
        userPreferencesRepository.appsScriptUrl,
        dialogs,
    ) { themeMode, credentials, hideAmounts, appsScriptUrl, dialogState ->
        val (login, password, url, lists) = dialogState
        SettingsUiState(
            themeMode = themeMode,
            login = credentials.login,
            hasPassword = credentials.hasPassword,
            hideAmounts = hideAmounts,
            appsScriptUrl = appsScriptUrl.url,
            isCustomAppsScriptUrl = appsScriptUrl.isCustom,
            loginDialog = login,
            passwordDialog = password,
            urlDialog = url,
            categories = lists.categories,
            categoriesDialog = lists.categoryDialogs.first,
            addCategoryDialog = lists.categoryDialogs.second,
            paymentMethods = lists.paymentMethods,
            paymentMethodsDialog = lists.paymentMethodDialogs.first,
            addPaymentMethodDialog = lists.paymentMethodDialogs.second,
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
            val code = appsScriptCodeLoader.load()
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
            userPreferencesRepository.setAppsScriptUrl(state.url)
            urlDialog.value = null
            expenseRepository.requestSync()
        }
    }

    /** "Restaurar padrão": apaga a URL das Configurações e volta a usar a do local.properties. */
    fun onUrlDialogRestoreDefault() {
        viewModelScope.launch {
            userPreferencesRepository.setAppsScriptUrl(null)
            urlDialog.value = null
            expenseRepository.requestSync()
        }
    }

    // endregion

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

    /** Altera o login na planilha (A2) e no celular; só fecha o popup se der certo. */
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
