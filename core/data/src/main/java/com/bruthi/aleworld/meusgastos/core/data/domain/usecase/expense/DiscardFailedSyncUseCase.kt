package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import javax.inject.Inject

/** "Descartar": esquece as operações recusadas pela planilha. */
class DiscardFailedSyncUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {
    suspend operator fun invoke() = repository.discardFailedOperations()
}
