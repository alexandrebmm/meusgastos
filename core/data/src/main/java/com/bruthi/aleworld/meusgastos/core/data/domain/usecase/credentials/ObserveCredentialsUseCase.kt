package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.credentials

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.model.Credentials
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Login e senha salvos (strings vazias enquanto nada tiver sido configurado). */
class ObserveCredentialsUseCase @Inject constructor(
    private val repository: CredentialsRepository,
) {
    operator fun invoke(): Flow<Credentials> = repository.credentials
}
