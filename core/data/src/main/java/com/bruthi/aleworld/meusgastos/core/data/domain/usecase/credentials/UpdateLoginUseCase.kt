package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.credentials

import com.bruthi.aleworld.meusgastos.core.data.domain.model.ChangeLoginResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import javax.inject.Inject

/** Troca o login primeiro na planilha e, se der certo, no celular. */
class UpdateLoginUseCase @Inject constructor(
    private val repository: CredentialsRepository,
) {
    suspend operator fun invoke(login: String): ChangeLoginResult = repository.updateLogin(login)
}
