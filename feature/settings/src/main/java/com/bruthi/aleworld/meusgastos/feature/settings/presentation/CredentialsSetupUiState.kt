package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.PasswordRequirement
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.missingPasswordRequirements

/**
 * Estado do primeiro acesso. [setupDialog] é null quando o popup "Configurar Credenciais"
 * não deve aparecer (já configurado, ainda carregando ou já respondido nesta abertura).
 */
data class CredentialsSetupUiState(
    /** Guia "Configurar planilha", exibido antes de tudo quando não há URL do Apps Script. */
    val spreadsheetGuide: SpreadsheetGuideState? = null,
    val setupDialog: CredentialsSetupDialogState? = null,
    /**
     * true para exibir o aviso de que a planilha já tem credenciais diferentes das
     * digitadas: o usuário deve entrar pela tela de Configurações.
     */
    val showAlreadyConfigured: Boolean = false,
)

/** Avisos de uma vez só do primeiro acesso. */
sealed interface CredentialsSetupEvent {

    /**
     * As credenciais digitadas eram as que já estavam na planilha: foram salvas no celular
     * e o app dá as boas-vindas a [login].
     */
    data class Welcome(val login: String) : CredentialsSetupEvent
}

/** Popup "Configurar Credenciais": Login, Senha e Confirmar senha. */
data class CredentialsSetupDialogState(
    val login: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    /** true enquanto a configuração está sendo enviada para a planilha. */
    val isSaving: Boolean = false,
    /** Falha ao falar com a planilha (ex.: sem internet); some ao editar qualquer campo. */
    val errorMessage: UiText? = null,
) {
    val missingRequirements: List<PasswordRequirement>
        get() = missingPasswordRequirements(password)

    val confirmationMatches: Boolean get() = confirmPassword == password

    /**
     * "Confirmar" só fica ativo com login preenchido, senha forte, confirmação idêntica e
     * nenhum envio em andamento.
     */
    val canConfirm: Boolean
        get() = login.isNotBlank() &&
            password.isNotEmpty() &&
            missingRequirements.isEmpty() &&
            confirmationMatches &&
            !isSaving
}

/** Guia "Configurar planilha". [appsScriptCode] é null enquanto o script é lido. */
data class SpreadsheetGuideState(
    val appsScriptCode: String? = null,
)
