package com.bruthi.aleworld.meusgastos.feature.add.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.PlaceSuggestionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Locais já usados, do mais usado para o menos usado, para sugerir ao digitar o Local. */
class ObservePlaceSuggestionsUseCase @Inject constructor(
    private val repository: PlaceSuggestionRepository,
) {
    operator fun invoke(): Flow<List<PlaceSuggestion>> = repository.observePlaceSuggestions()
}
