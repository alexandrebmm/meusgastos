package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.credentials

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import javax.inject.Inject

/** A senha salva (vazia se ainda não configurada). */
class GetCurrentPasswordUseCase @Inject constructor(
    private val repository: CredentialsRepository,
) {
    suspend operator fun invoke(): String = repository.currentPassword()
}
