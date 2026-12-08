package com.bruthi.aleworld.meusgastos.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Implementação com Preferences DataStore (arquivo "user_preferences" no aparelho). */
@Singleton
class DataStoreUserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesRepository {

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

    private companion object {
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        val HIDE_AMOUNTS_KEY = booleanPreferencesKey("hide_amounts")
    }
}
