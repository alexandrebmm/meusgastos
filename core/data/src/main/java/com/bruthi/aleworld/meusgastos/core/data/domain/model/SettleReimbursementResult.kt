package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Resultado de [ExpenseRepository.settleReimbursement]. */
sealed interface SettleReimbursementResult {

    /**
     * Preço, Forma e data gravados no celular. Se a linha já estava na planilha, a mudança
     * entrou na fila de envio (vai quando houver internet).
     */
    data object Success : SettleReimbursementResult

    /** O gasto não está mais no celular; nada foi alterado. */
    data class Failure(val error: AppError) : SettleReimbursementResult
}
