package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Resultado de [CredentialsRepository.signIn]. */
sealed interface SignInResult {

    /** Login e senha conferem com os da planilha e foram salvos no celular. */
    data object Success : SignInResult

    /** A planilha recusou: login ou senha diferentes dos da aba "Configurações". */
    data object WrongCredentials : SignInResult

    /** Não deu para falar com a planilha (sem internet, URL não configurada, erro do script). */
    data class Failure(val error: AppError) : SignInResult
}
