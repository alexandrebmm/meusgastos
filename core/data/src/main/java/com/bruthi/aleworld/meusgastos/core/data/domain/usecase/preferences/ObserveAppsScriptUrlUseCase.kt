package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences

import com.bruthi.aleworld.meusgastos.core.data.domain.model.AppsScriptUrl
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** URL do Web App em uso (a das Configurações ou, sem ela, a do `local.properties`). */
class ObserveAppsScriptUrlUseCase @Inject constructor(
    private val repository: UserPreferencesRepository,
) {
    operator fun invoke(): Flow<AppsScriptUrl> = repository.appsScriptUrl
}
