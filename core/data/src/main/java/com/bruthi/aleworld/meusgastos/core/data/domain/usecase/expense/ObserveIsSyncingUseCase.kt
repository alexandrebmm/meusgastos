package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** true enquanto a sincronização com a planilha estiver rodando de fato. */
class ObserveIsSyncingUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {
    operator fun invoke(): Flow<Boolean> = repository.isSyncing
}
