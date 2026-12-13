package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.PasswordRequirement
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.missingPasswordRequirements

/**
 * Estado da tela "Configurações". Os estados dos popups (login, senha e URL) são null
 * enquanto o respectivo popup estiver fechado. As Áreas e as Formas são editadas nas
 * telas próprias ("Áreas" e "Formas").
 */
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val login: String = "",
    /** false enquanto não houver senha salva no celular. */
    val hasPassword: Boolean = false,
    /** "Ocultar valores": esconde os valores exibidos no app (não os campos de digitação). */
    val hideAmounts: Boolean = false,
    /** "Biometria": pede a identificação ao abrir "Listar" e "Detalhes". */
    val requireBiometrics: Boolean = false,
    /** URL do Web App em uso (a das Configurações ou a do `local.properties`). */
    val appsScriptUrl: String = "",
    /** true se [appsScriptUrl] foi informada nas Configurações. */
    val isCustomAppsScriptUrl: Boolean = false,
    /** Popup "URL do Apps Script"; null com o popup fechado. */
    val urlDialog: AppsScriptUrlDialogState? = null,
    val loginDialog: LoginDialogState? = null,
    val passwordDialog: PasswordDialogState? = null,
    /**
     * Popup "Entrar", aberto ao tocar em Login ou Senha enquanto não há senha salva no
     * celular; null com o popup fechado.
     */
    val signInDialog: SignInDialogState? = null,
    /** Áreas do usuário (só para o resumo "16 áreas"; a edição é na tela "Áreas"). */
    val categories: List<ExpenseCategory> = emptyList(),
    /** Formas do usuário (só para o resumo "6 formas"; a edição é na tela "Formas"). */
    val paymentMethods: List<PaymentMethod> = emptyList(),
)

/** Popup "Alterar Login". */
data class LoginDialogState(
    val login: String = "",
    /** true enquanto o novo login está sendo enviado para a planilha. */
    val isSaving: Boolean = false,
    /** Falha ao alterar na planilha; some ao editar o campo. */
    val errorMessage: UiText? = null,
) {
    val canConfirm: Boolean get() = login.isNotBlank() && !isSaving
}

/**
 * Popup "Entrar": login e senha que já estão na aba Configurações da planilha. Não exige os
 * critérios de segurança (é a senha que já existe, não uma nova).
 */
data class SignInDialogState(
    val login: String = "",
    val password: String = "",
    /** true depois que a planilha recusou login ou senha; volta a false ao editar um deles. */
    val isWrongCredentials: Boolean = false,
    /** true enquanto as credenciais são conferidas na planilha. */
    val isSigningIn: Boolean = false,
    /** Falha ao falar com a planilha (ex.: sem internet); some ao editar qualquer campo. */
    val errorMessage: UiText? = null,
) {
    /** "Entrar" só fica ativo com os dois campos preenchidos e nada em andamento. */
    val canConfirm: Boolean
        get() = login.isNotBlank() &&
            password.isNotEmpty() &&
            !isWrongCredentials &&
            !isSigningIn
}

/** Popup "Alterar Senha": senha atual, nova senha e confirmação. */
data class PasswordDialogState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    /** true depois que a planilha recusou a senha atual; volta a false ao editá-la. */
    val isCurrentPasswordWrong: Boolean = false,
    /** true enquanto a troca está sendo enviada para a planilha. */
    val isSaving: Boolean = false,
    /** Falha ao falar com a planilha (ex.: sem internet); some ao editar qualquer campo. */
    val errorMessage: UiText? = null,
) {
    /** Critérios de segurança que a nova senha ainda não cumpre. */
    val missingRequirements: List<PasswordRequirement>
        get() = missingPasswordRequirements(newPassword)

    val confirmationMatches: Boolean get() = confirmPassword == newPassword

    /**
     * "Alterar" só fica ativo com tudo preenchido, senha forte, confirmação idêntica e
     * nenhuma troca em andamento.
     */
    val canConfirm: Boolean
        get() = currentPassword.isNotEmpty() &&
            newPassword.isNotEmpty() &&
            missingRequirements.isEmpty() &&
            confirmationMatches &&
            !isCurrentPasswordWrong &&
            !isSaving
}

/** Popup "URL do Apps Script". */
data class AppsScriptUrlDialogState(
    val url: String = "",
    /** true se a URL atual veio das Configurações (aí "Restaurar padrão" faz sentido). */
    val isCustom: Boolean = false,
    /** Script da planilha, para o botão "Copiar script"; null enquanto é lido. */
    val appsScriptCode: String? = null,
) {
    /** Formato do Web App: começa com "https://" e termina em "/exec". */
    val isValid: Boolean
        get() = url.trim().let { it.startsWith("https://") && it.endsWith("/exec") }

    /** Só mostra o erro depois que algo foi digitado. */
    val showError: Boolean get() = url.isNotBlank() && !isValid
}
