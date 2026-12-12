package com.bruthi.aleworld.meusgastos.feature.add.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringPrefillRequests
import javax.inject.Inject

/** Pede para "Adicionar" vir preenchida com o gasto recorrente [id] (toque no lembrete). */
class RequestRecurringPrefillUseCase @Inject constructor(
    private val prefillRequests: RecurringPrefillRequests,
) {
    operator fun invoke(id: Long) = prefillRequests.request(id)
}
