package com.bruthi.aleworld.meusgastos.feature.settings.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.settings.data.appsscript.AppsScriptCodeLoader
import javax.inject.Inject

/** O script da planilha (Code.gs), para copiar ao usuário; null se não der para ler. */
class LoadAppsScriptCodeUseCase @Inject constructor(
    private val loader: AppsScriptCodeLoader,
) {
    suspend operator fun invoke(): String? = loader.load()
}
