package com.bruthi.aleworld.meusgastos.feature.settings

import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode

/**
 * Estado da tela "Configurações". Os estados dos popups (login, senha, URL, Áreas, Formas
 * e os de criação) são null enquanto o respectivo popup estiver fechado.
 */
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val login: String = "",
    /** false enquanto não houver senha salva no celular. */
    val hasPassword: Boolean = false,
    /** "Ocultar valores": esconde os valores exibidos no app (não os campos de digitação). */
    val hideAmounts: Boolean = false,
    /** URL do Web App em uso (a das Configurações ou a do `local.properties`). */
    val appsScriptUrl: String = "",
    /** true se [appsScriptUrl] foi informada nas Configurações. */
    val isCustomAppsScriptUrl: Boolean = false,
    /** Popup "URL do Apps Script"; null com o popup fechado. */
    val urlDialog: AppsScriptUrlDialogState? = null,
    val loginDialog: LoginDialogState? = null,
    val passwordDialog: PasswordDialogState? = null,
    /** Áreas do usuário, na ordem da planilha (aba Configurações, colunas C a E). */
    val categories: List<ExpenseCategory> = emptyList(),
    /** Popup "Áreas"; null com o popup fechado. */
    val categoriesDialog: ColoredItemsDialogState? = null,
    /** Popup "Nova Área" (abre por cima do popup "Áreas"); null com o popup fechado. */
    val addCategoryDialog: AddColoredItemDialogState? = null,
    /** Formas do usuário, na ordem da planilha (aba Configurações, colunas F a J). */
    val paymentMethods: List<PaymentMethod> = emptyList(),
    /** Popup "Formas"; null com o popup fechado. */
    val paymentMethodsDialog: ColoredItemsDialogState? = null,
    /** Popup "Nova Forma" (abre por cima do popup "Formas"); null com o popup fechado. */
    val addPaymentMethodDialog: AddColoredItemDialogState? = null,
)

/** Popup "Alterar Login". */
data class LoginDialogState(
    val login: String = "",
    /** true enquanto o novo login está sendo enviado para a planilha. */
    val isSaving: Boolean = false,
    /** Falha ao alterar na planilha; some ao editar o campo. */
    val errorMessage: String? = null,
) {
    val canConfirm: Boolean get() = login.isNotBlank() && !isSaving
}

/**
 * Popup "Alterar Senha".
 *
 * Com [requiresCurrentPassword] = false (não há senha salva no celular), o popup só tem
 * Nova senha e Confirmar nova senha: a senha digitada é conferida com a célula B2 da
 * planilha e salva no celular, sem exigir os critérios de segurança (é a senha que já
 * está na planilha).
 */
data class PasswordDialogState(
    val requiresCurrentPassword: Boolean = true,
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    /**
     * true depois que a planilha recusou a senha: a atual (com [requiresCurrentPassword])
     * ou a digitada (sem). Volta a false ao editar o campo conferido.
     */
    val isCurrentPasswordWrong: Boolean = false,
    /** true enquanto a troca está sendo enviada para a planilha. */
    val isSaving: Boolean = false,
    /** Falha ao falar com a planilha (ex.: sem internet); some ao editar qualquer campo. */
    val errorMessage: String? = null,
) {
    /** Critérios de segurança pendentes; só valem quando é uma senha nova de verdade. */
    val missingRequirements: List<PasswordRequirement>
        get() = if (requiresCurrentPassword) missingPasswordRequirements(newPassword) else emptyList()

    val confirmationMatches: Boolean get() = confirmPassword == newPassword

    /**
     * "Alterar" só fica ativo com tudo preenchido, senha forte, confirmação idêntica e
     * nenhuma troca em andamento.
     */
    val canConfirm: Boolean
        get() = (!requiresCurrentPassword || currentPassword.isNotEmpty()) &&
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
