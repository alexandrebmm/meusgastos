package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Resultado de [MonthlyTotalRepository.closeMonth]. */
sealed interface CloseMonthResult {

    /** O mês ficou encerrado no celular; a planilha recebe a linha "encerrado" no envio. */
    data object Success : CloseMonthResult

    /**
     * Não foi possível finalizar: [error] é [AppError.MonthNotPast], [AppError.MonthNotSynced]
     * ou [AppError.PendingReimbursementsInMonth].
     */
    data class Failure(val error: AppError) : CloseMonthResult
}
