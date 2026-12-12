package com.bruthi.aleworld.meusgastos.feature.settings.data.appsscript

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lê o script da planilha (Code.gs), empacotado como asset a partir da pasta `apps-script`
 * do projeto (ver o build.gradle.kts deste módulo). Usado pelo guia do primeiro acesso e
 * pelo popup "URL do Apps Script", para copiar o script ao usuário.
 */
@Singleton
class AppsScriptCodeLoader @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    /** Conteúdo do Code.gs, ou null se não der para ler. */
    suspend fun load(): String? = withContext(Dispatchers.IO) {
        try {
            context.assets.open(ASSET_NAME).bufferedReader().use { it.readText() }
        } catch (e: IOException) {
            Log.e(TAG, "Não foi possível ler o $ASSET_NAME dos assets", e)
            null
        }
    }

    private companion object {
        const val TAG = "AppsScriptCodeLoader"
        const val ASSET_NAME = "Code.gs"
    }
}
