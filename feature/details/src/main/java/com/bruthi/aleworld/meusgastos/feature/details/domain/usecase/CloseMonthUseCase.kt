package com.bruthi.aleworld.meusgastos.feature.details.domain.usecase

import com.bruthi.aleworld.meusgastos.core.data.domain.model.CloseMonthResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import java.time.YearMonth
import javax.inject.Inject

/**
 * "Finalizar" um mês que já terminou: ele fica encerrado (só para consulta) e a planilha
 * recebe a linha "encerrado" no fim da aba, pela fila de envio.
 */
class CloseMonthUseCase @Inject constructor(
    private val repository: MonthlyTotalRepository,
) {
    suspend operator fun invoke(month: YearMonth): CloseMonthResult = repository.closeMonth(month)
}
