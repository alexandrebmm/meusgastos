package com.bruthi.aleworld.meusgastos.core.data.domain.repository

import com.bruthi.aleworld.meusgastos.core.data.domain.model.AppsScriptUrl
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/** Preferências do usuário, guardadas no aparelho (não vão para a planilha). */
interface UserPreferencesRepository {

    /** Tema escolhido; [ThemeMode.SYSTEM] enquanto nada tiver sido escolhido. */
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(themeMode: ThemeMode)

    /** true para esconder os valores exibidos (como a senha); false por padrão. */
    val hideAmounts: Flow<Boolean>

    suspend fun setHideAmounts(hide: Boolean)

    /** true para pedir a biometria ao abrir "Listar" e "Detalhes"; false por padrão. */
    val requireBiometrics: Flow<Boolean>

    suspend fun setRequireBiometrics(require: Boolean)

    /** URL do Web App em uso (a das Configurações ou, sem ela, a do `local.properties`). */
    val appsScriptUrl: Flow<AppsScriptUrl>

    /** Guarda a URL informada nas Configurações; null volta a usar a do `local.properties`. */
    suspend fun setAppsScriptUrl(url: String?)
}
