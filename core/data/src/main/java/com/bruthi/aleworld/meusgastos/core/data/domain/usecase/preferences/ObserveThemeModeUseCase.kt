package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Tema escolhido pelo usuário. */
class ObserveThemeModeUseCase @Inject constructor(
    private val repository: UserPreferencesRepository,
) {
    operator fun invoke(): Flow<ThemeMode> = repository.themeMode
}
