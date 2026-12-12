package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Resultado de [CredentialsRepository.changePassword] e [CredentialsRepository.useExistingPassword]. */
sealed interface ChangePasswordResult {

    /** Senha salva no celular (e, em [CredentialsRepository.changePassword], trocada também na célula B2). */
    data object Success : ChangePasswordResult

    /**
     * A senha conferida não é a da célula B2; nada foi alterado. Em [CredentialsRepository.changePassword] é a
     * senha atual; em [CredentialsRepository.useExistingPassword], a senha digitada.
     */
    data object WrongCurrentPassword : ChangePasswordResult

    /** Não deu para falar com a planilha (sem internet, URL não configurada, erro do script). */
    data class Failure(val error: AppError) : ChangePasswordResult
}
