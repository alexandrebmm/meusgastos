package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import javax.inject.Inject

/** "Tentar agora": as operações recusadas pela planilha voltam para a fila de envio. */
class RetryFailedSyncUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {
    suspend operator fun invoke() = repository.retryFailedOperations()
}
