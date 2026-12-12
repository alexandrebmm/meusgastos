package com.bruthi.aleworld.meusgastos.feature.add.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringExpenseRepository
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringPrefillRequests
import javax.inject.Inject

/**
 * Pega o gasto recorrente [id] para preencher "Adicionar" e dá o pedido de preenchimento
 * por atendido. Null se ele não existir mais.
 */
class TakeRecurringPrefillUseCase @Inject constructor(
    private val repository: RecurringExpenseRepository,
    private val prefillRequests: RecurringPrefillRequests,
) {
    suspend operator fun invoke(id: Long): RecurringExpense? {
        val recurring = repository.getRecurringExpense(id)
        prefillRequests.consume(id)
        return recurring
    }
}
