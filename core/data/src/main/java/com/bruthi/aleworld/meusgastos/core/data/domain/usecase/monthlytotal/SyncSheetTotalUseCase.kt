package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.monthlytotal

import com.bruthi.aleworld.meusgastos.core.data.domain.model.SheetReadResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import java.time.YearMonth
import javax.inject.Inject

/** Traz só o total (célula B1) da aba de um mês (precisa de internet). */
class SyncSheetTotalUseCase @Inject constructor(
    private val repository: MonthlyTotalRepository,
) {
    suspend operator fun invoke(month: YearMonth): SheetReadResult =
        repository.syncSheetTotal(month)
}
