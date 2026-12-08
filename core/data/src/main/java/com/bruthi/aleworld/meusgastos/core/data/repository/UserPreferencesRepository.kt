package com.bruthi.aleworld.meusgastos.core.data.repository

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
}
