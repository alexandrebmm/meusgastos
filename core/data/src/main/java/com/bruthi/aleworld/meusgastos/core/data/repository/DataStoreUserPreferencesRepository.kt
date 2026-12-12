package com.bruthi.aleworld.meusgastos.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bruthi.aleworld.meusgastos.core.data.domain.model.AppsScriptUrl
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptConfig
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptUrlProvider
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

/**
 * Implementação com Preferences DataStore (arquivo "user_preferences" no aparelho). Também
 * fornece à camada de rede a URL do Web App informada nas Configurações.
 */
@Singleton
class DataStoreUserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesRepository, AppsScriptUrlProvider {

    /** Se o arquivo não puder ser lido, segue com os valores padrão em vez de travar o app. */
    private val preferences: Flow<Preferences> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }

    override val themeMode: Flow<ThemeMode> = preferences
        .map { preferences ->
            preferences[THEME_MODE_KEY]
                ?.let { stored -> ThemeMode.entries.firstOrNull { it.name == stored } }
                ?: ThemeMode.SYSTEM
        }
        .distinctUntilChanged()

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { preferences -> preferences[THEME_MODE_KEY] = themeMode.name }
    }

    override val hideAmounts: Flow<Boolean> = preferences
        .map { preferences -> preferences[HIDE_AMOUNTS_KEY] ?: false }
        .distinctUntilChanged()

    override suspend fun setHideAmounts(hide: Boolean) {
        dataStore.edit { preferences -> preferences[HIDE_AMOUNTS_KEY] = hide }
    }

    override val requireBiometrics: Flow<Boolean> = preferences
        .map { preferences -> preferences[REQUIRE_BIOMETRICS_KEY] ?: false }
        .distinctUntilChanged()

    override suspend fun setRequireBiometrics(require: Boolean) {
        dataStore.edit { preferences -> preferences[REQUIRE_BIOMETRICS_KEY] = require }
    }

    override val appsScriptUrl: Flow<AppsScriptUrl> = preferences
        .map { preferences -> preferences[APPS_SCRIPT_URL_KEY].toAppsScriptUrl() }
        .distinctUntilChanged()

    override suspend fun setAppsScriptUrl(url: String?) {
        dataStore.edit { preferences ->
            val trimmed = url?.trim().orEmpty()
            if (trimmed.isEmpty()) {
                preferences.remove(APPS_SCRIPT_URL_KEY)
            } else {
                preferences[APPS_SCRIPT_URL_KEY] = trimmed
            }
        }
    }

    /**
     * Leitura síncrona para o interceptor de rede (roda fora da thread principal). Depois
     * da primeira leitura, o DataStore responde da memória.
     */
    override fun customExecUrl(): String? = runBlocking {
        preferences.first()[APPS_SCRIPT_URL_KEY]
    }

    private fun String?.toAppsScriptUrl(): AppsScriptUrl =
        if (isNullOrBlank()) {
            AppsScriptUrl(url = AppsScriptConfig.DEFAULT_EXEC_URL, isCustom = false)
        } else {
            AppsScriptUrl(url = this, isCustom = true)
        }

    private companion object {
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        val HIDE_AMOUNTS_KEY = booleanPreferencesKey("hide_amounts")
        val REQUIRE_BIOMETRICS_KEY = booleanPreferencesKey("require_biometrics")
        val APPS_SCRIPT_URL_KEY = stringPreferencesKey("apps_script_url")
    }
}
