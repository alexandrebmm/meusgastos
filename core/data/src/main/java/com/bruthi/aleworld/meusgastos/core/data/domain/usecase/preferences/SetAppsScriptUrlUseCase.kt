package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import javax.inject.Inject

/** Guarda a URL informada; null volta a usar a do `local.properties`. */
class SetAppsScriptUrlUseCase @Inject constructor(
    private val repository: UserPreferencesRepository,
) {
    suspend operator fun invoke(url: String?) = repository.setAppsScriptUrl(url)
}
