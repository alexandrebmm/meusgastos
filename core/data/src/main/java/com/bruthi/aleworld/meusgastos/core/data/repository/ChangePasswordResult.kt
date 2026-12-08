package com.bruthi.aleworld.meusgastos.core.data.repository

/** Resultado de [CredentialsRepository.changePassword]. */
sealed interface ChangePasswordResult {

    /** Senha trocada na planilha (célula B3) e no celular. */
    data object Success : ChangePasswordResult

    /** A senha atual digitada não é a da célula B3; nada foi alterado. */
    data object WrongCurrentPassword : ChangePasswordResult

    /** Não deu para falar com a planilha (sem internet, URL não configurada, erro do script). */
    data class Failure(val message: String) : ChangePasswordResult
}
