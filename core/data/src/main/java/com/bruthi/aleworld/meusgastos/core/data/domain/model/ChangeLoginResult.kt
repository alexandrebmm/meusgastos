package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Resultado de [CredentialsRepository.updateLogin]. */
sealed interface ChangeLoginResult {

    /**
     * Login salvo no celular e, havendo senha salva, também na célula A2 da planilha.
     * Sem senha salva, a planilha não é alterada (não há como se autenticar).
     */
    data object Success : ChangeLoginResult

    /** A planilha recusou a senha salva no celular (ex.: a B2 foi alterada à mão). */
    data object WrongPassword : ChangeLoginResult

    /** Não deu para falar com a planilha (sem internet, URL não configurada, erro do script). */
    data class Failure(val error: AppError) : ChangeLoginResult
}
