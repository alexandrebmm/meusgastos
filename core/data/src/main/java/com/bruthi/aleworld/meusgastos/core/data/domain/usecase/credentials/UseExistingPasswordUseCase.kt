package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.credentials

import com.bruthi.aleworld.meusgastos.core.data.domain.model.ChangePasswordResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import javax.inject.Inject

/** Confere se a senha é a da planilha e, se for, salva no celular. */
class UseExistingPasswordUseCase @Inject constructor(
    private val repository: CredentialsRepository,
) {
    suspend operator fun invoke(password: String): ChangePasswordResult =
        repository.useExistingPassword(password)
}
