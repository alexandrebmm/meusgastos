package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Resultado de [CredentialsRepository.setupCredentials]. */
sealed interface SetupCredentialsResult {

    /** Aba "Configurações" criada na planilha e credenciais salvas no celular. */
    data object Success : SetupCredentialsResult

    /**
     * A planilha já tinha a aba "Configurações" com esse mesmo login e senha: nada foi
     * alterado na planilha e as credenciais foram salvas no celular.
     */
    data object SignedIn : SetupCredentialsResult

    /** A planilha já tem a aba "Configurações" com outras credenciais; nada foi alterado. */
    data object AlreadyConfigured : SetupCredentialsResult

    /** Não deu para falar com a planilha (sem internet, URL não configurada, erro do script). */
    data class Failure(val error: AppError) : SetupCredentialsResult
}
