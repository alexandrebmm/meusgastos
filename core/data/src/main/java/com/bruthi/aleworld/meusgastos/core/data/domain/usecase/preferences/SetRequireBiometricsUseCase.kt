package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import javax.inject.Inject

/** Liga ou desliga o pedido de biometria. */
class SetRequireBiometricsUseCase @Inject constructor(
    private val repository: UserPreferencesRepository,
) {
    suspend operator fun invoke(require: Boolean) = repository.setRequireBiometrics(require)
}
