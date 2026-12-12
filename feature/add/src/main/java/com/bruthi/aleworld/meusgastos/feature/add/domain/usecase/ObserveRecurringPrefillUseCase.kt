package com.bruthi.aleworld.meusgastos.feature.add.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringPrefillRequests
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

/** Id do gasto recorrente que "Adicionar" deve preencher (toque no lembrete), ou null. */
class ObserveRecurringPrefillUseCase @Inject constructor(
    private val prefillRequests: RecurringPrefillRequests,
) {
    operator fun invoke(): StateFlow<Long?> = prefillRequests.pending
}
