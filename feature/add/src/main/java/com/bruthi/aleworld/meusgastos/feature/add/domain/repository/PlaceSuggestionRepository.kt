package com.bruthi.aleworld.meusgastos.feature.add.domain.repository

import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import kotlinx.coroutines.flow.Flow

/** Locais já usados nos gastos do celular, para sugerir ao digitar o Local. */
interface PlaceSuggestionRepository {

    /**
     * Um item por Local (sem diferenciar maiúsculas), do mais usado para o menos usado e,
     * no empate, do usado mais recentemente. Acompanha os gastos e as listas de Áreas e
     * Formas.
     */
    fun observePlaceSuggestions(): Flow<List<PlaceSuggestion>>
}
