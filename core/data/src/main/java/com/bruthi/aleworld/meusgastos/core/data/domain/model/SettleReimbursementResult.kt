package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Resultado de [ExpenseRepository.settleReimbursement]. */
sealed interface SettleReimbursementResult {

    /** Preço e Forma gravados no celular e, se a linha já estava na planilha, nela também. */
    data object Success : SettleReimbursementResult

    /** A linha não foi encontrada na aba do mês (pode ter sido alterada ou apagada). */
    data object NotFoundInSheet : SettleReimbursementResult

    /** Não deu para falar com a planilha, senha recusada ou outro erro; nada foi alterado. */
    data class Failure(val error: AppError) : SettleReimbursementResult
}
