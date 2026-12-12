package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import javax.inject.Inject

/** Liga ou desliga o "esconder valores". */
class SetHideAmountsUseCase @Inject constructor(
    private val repository: UserPreferencesRepository,
) {
    suspend operator fun invoke(hide: Boolean) = repository.setHideAmounts(hide)
}
