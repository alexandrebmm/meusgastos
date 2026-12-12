package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.monthlytotal

import com.bruthi.aleworld.meusgastos.core.data.domain.model.SheetReadResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import javax.inject.Inject

/** Atualiza a lista de abas de mês da planilha (precisa de internet). */
class RefreshSheetMonthsUseCase @Inject constructor(
    private val repository: MonthlyTotalRepository,
) {
    suspend operator fun invoke(): SheetReadResult = repository.refreshSheetMonths()
}
