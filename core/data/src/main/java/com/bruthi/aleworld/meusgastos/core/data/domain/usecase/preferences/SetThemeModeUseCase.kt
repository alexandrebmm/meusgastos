package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import javax.inject.Inject

/** Guarda o tema escolhido. */
class SetThemeModeUseCase @Inject constructor(
    private val repository: UserPreferencesRepository,
) {
    suspend operator fun invoke(themeMode: ThemeMode) = repository.setThemeMode(themeMode)
}
