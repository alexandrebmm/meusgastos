package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.credentials

import com.bruthi.aleworld.meusgastos.core.data.domain.model.ChangePasswordResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import javax.inject.Inject

/** Troca a senha primeiro na planilha e, se der certo, no celular. */
class ChangePasswordUseCase @Inject constructor(
    private val repository: CredentialsRepository,
) {
    suspend operator fun invoke(currentPassword: String, newPassword: String): ChangePasswordResult =
        repository.changePassword(currentPassword, newPassword)
}
