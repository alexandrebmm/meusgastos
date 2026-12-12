package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import java.time.YearMonth
import javax.inject.Inject

/** Agenda uma sincronização com a planilha (envia os pendentes e traz a aba de [month]). */
class RequestSyncUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {
    operator fun invoke(month: YearMonth = YearMonth.now()) = repository.requestSync(month)
}
