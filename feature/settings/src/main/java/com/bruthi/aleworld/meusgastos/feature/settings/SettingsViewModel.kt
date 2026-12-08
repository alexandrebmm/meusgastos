package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.repository.CategoryChangeResult
import com.bruthi.aleworld.meusgastos.core.data.repository.CategoryRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.ChangeLoginResult
import com.bruthi.aleworld.meusgastos.core.data.repository.ChangePasswordResult
import com.bruthi.aleworld.meusgastos.core.data.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.core.model.parseHexColor
import com.bruthi.aleworld.meusgastos.core.model.toHexColor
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
) : ViewModel() {

    private val loginDialog = MutableStateFlow<LoginDialogState?>(null)
    private val passwordDialog = MutableStateFlow<PasswordDialogState?>(null)
    private val urlDialog = MutableStateFlow<AppsScriptUrlDialogState?>(null)
    private val categoriesDialog = MutableStateFlow<CategoriesDialogState?>(null)
    private val addCategoryDialog = MutableStateFlow<AddCategoryDialogState?>(null)

    /** As Áreas e os seus dois popups juntos. */
    private val categoryState = combine(
        categoryRepository.observeCategories(),
        categoriesDialog,
        addCategoryDialog,
        ::Triple,
    )

    /** Os popups e as Áreas juntos (o combine aceita no máximo 5 fluxos). */
    private val dialogs = combine(
        loginDialog,
        passwordDialog,
        urlDialog,
        categoryState,
    ) { login, password, url, categories -> Dialogs(login, password, url, categories) }

    /** Agrupa os popups para caber no combine principal. */
    private data class Dialogs(
        val login: LoginDialogState?,
        val password: PasswordDialogState?,
        val url: AppsScriptUrlDialogState?,
        val categories: Triple<List<ExpenseCategory>, CategoriesDialogState?, AddCategoryDialogState?>,
    )

    val uiState: StateFlow<SettingsUiState> = combine(
        userPreferencesRepository.themeMode,
        credentialsRepository.credentials,
        userPreferencesRepository.hideAmounts,
        userPreferencesRepository.appsScriptUrl,
        dialogs,
    ) { themeMode, credentials, hideAmounts, appsScriptUrl, dialogState ->
        val (login, password, url, categoryTriple) = dialogState
        val (categories, categoriesPopup, addCategoryPopup) = categoryTriple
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
            categories = categories,
            categoriesDialog = categoriesPopup,
            addCategoryDialog = addCategoryPopup,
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

    // region Áreas

    fun onEditCategoriesClick() {
        categoriesDialog.value = CategoriesDialogState()
    }

    /** Não fecha enquanto uma Área está sendo removida. */
    fun onCategoriesDialogDismiss() {
        if (categoriesDialog.value?.isRemoving == true) return
        categoriesDialog.value = null
    }

    /**
     * Remove a Área na planilha e no celular. Se houver gastos com ela (no celular ou na
     * planilha), não remove e explica o motivo no popup.
     */
    fun onRemoveCategory(name: String) {
        val state = categoriesDialog.value ?: return
        if (state.isRemoving) return
        categoriesDialog.value = state.copy(removingName = name, errorMessage = null)
        viewModelScope.launch {
            val errorMessage = when (val result = categoryRepository.removeCategory(name)) {
                CategoryChangeResult.Success -> null
                is CategoryChangeResult.InUse -> inUseMessage(result.names.ifEmpty { listOf(name) })
                is CategoryChangeResult.Failure -> result.message
            }
            categoriesDialog.update { it?.copy(removingName = null, errorMessage = errorMessage) }
        }
    }

    /** Abre o popup "Nova Área", já sabendo quais nomes estão em uso. */
    fun onAddCategoryClick() {
        categoriesDialog.update { it?.copy(errorMessage = null) }
        addCategoryDialog.value = AddCategoryDialogState(
            existingNames = uiState.value.categories.map { it.name.lowercase() }.toSet(),
        )
    }

    fun onAddCategoryNameChange(name: String) {
        addCategoryDialog.update { it?.copy(name = name, errorMessage = null) }
    }

    /** Cor tocada na paleta: vira o fundo e preenche o "Código do fundo". */
    fun onAddCategoryColorSelect(color: Long) {
        addCategoryDialog.update {
            it?.copy(backgroundColor = color, hexText = color.toHexColor(), errorMessage = null)
        }
    }

    /** Código digitado: o fundo só muda quando o código é válido ("#rrggbb"). */
    fun onAddCategoryHexChange(text: String) {
        val trimmed = text.trim().take(MAX_HEX_LENGTH)
        addCategoryDialog.update {
            it?.copy(hexText = trimmed, backgroundColor = parseHexColor(trimmed), errorMessage = null)
        }
    }

    /** Cor da letra escolhida (branca ou preta); passa a valer no lugar da automática. */
    fun onAddCategoryContentColorSelect(color: Long) {
        addCategoryDialog.update { it?.copy(contentColor = color, errorMessage = null) }
    }

    /** Não fecha enquanto a Área está sendo gravada. */
    fun onAddCategoryDismiss() {
        if (addCategoryDialog.value?.isSaving == true) return
        addCategoryDialog.value = null
    }

    /** Grava a nova Área na planilha e no celular; só fecha o popup se der certo. */
    fun onAddCategoryConfirm() {
        val state = addCategoryDialog.value ?: return
        val background = state.backgroundColor ?: return
        val content = state.effectiveContentColor ?: return
        if (!state.canConfirm) return
        addCategoryDialog.update { it?.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            val result = categoryRepository.addCategory(
                name = state.name.trim(),
                backgroundColor = background,
                contentColor = content,
            )
            when (result) {
                CategoryChangeResult.Success -> addCategoryDialog.value = null
                is CategoryChangeResult.InUse -> addCategoryDialog.update {
                    it?.copy(isSaving = false, errorMessage = inUseMessage(result.names))
                }
                is CategoryChangeResult.Failure -> addCategoryDialog.update {
                    it?.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    private fun inUseMessage(names: List<String>): String =
        if (names.size == 1) {
            "Não dá para remover: há gastos com a Área ${names.single()}."
        } else {
            "Não dá para remover: há gastos com as Áreas ${names.joinToString(", ")}."
        }

    // endregion
}

/** Tamanho máximo do código do fundo: "#" e seis dígitos. */
private const val MAX_HEX_LENGTH = 7
