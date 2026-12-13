package com.bruthi.aleworld.meusgastos.feature.settings.domain.usecase

import com.bruthi.aleworld.meusgastos.core.data.domain.model.SignInResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import javax.inject.Inject

/**
 * Entra com o login e a senha que já estão na planilha (aba "Configurações"): se
 * conferirem, ficam salvos no celular. Não altera a planilha.
 */
class SignInUseCase @Inject constructor(
    private val repository: CredentialsRepository,
) {
    suspend operator fun invoke(login: String, password: String): SignInResult =
        repository.signIn(login, password)
}
