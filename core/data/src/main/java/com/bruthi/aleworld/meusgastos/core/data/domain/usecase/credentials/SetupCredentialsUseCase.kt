package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.credentials

import com.bruthi.aleworld.meusgastos.core.data.domain.model.SetupCredentialsResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import javax.inject.Inject

/** Configuração inicial: cria a aba "Configurações" na planilha e salva login e senha. */
class SetupCredentialsUseCase @Inject constructor(
    private val repository: CredentialsRepository,
) {
    suspend operator fun invoke(login: String, password: String): SetupCredentialsResult =
        repository.setupCredentials(login, password)
}
