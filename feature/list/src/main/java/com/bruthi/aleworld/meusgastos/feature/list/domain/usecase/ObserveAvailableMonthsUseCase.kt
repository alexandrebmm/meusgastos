package com.bruthi.aleworld.meusgastos.feature.list.domain.usecase

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Meses do menu, do mais recente para o mais antigo: os que têm gastos no celular e as
 * abas de mês da planilha que ainda não estão nele (os mesmos da tela "Detalhes").
 */
class ObserveAvailableMonthsUseCase @Inject constructor(
    private val repository: MonthlyTotalRepository,
) {
    operator fun invoke(): Flow<List<YearMonth>> =
        repository.observeMonthlyTotals()
            .map { totals -> totals.map { it.month } }
            .distinctUntilChanged()
}
