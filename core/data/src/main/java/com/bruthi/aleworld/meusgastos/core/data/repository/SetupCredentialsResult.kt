package com.bruthi.aleworld.meusgastos.core.data.repository

/** Resultado de [CredentialsRepository.setupCredentials]. */
sealed interface SetupCredentialsResult {

    /** Aba "Configurações" criada na planilha e credenciais salvas no celular. */
    data object Success : SetupCredentialsResult

    /** A planilha já tem a aba "Configurações"; nada foi alterado. */
    data object AlreadyConfigured : SetupCredentialsResult

    /** Não deu para falar com a planilha (sem internet, URL não configurada, erro do script). */
    data class Failure(val message: String) : SetupCredentialsResult
}
