package com.bruthi.aleworld.meusgastos.feature.add.domain.usecase

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Meses encerrados (finalizados na tela "Detalhes"): não aceitam gastos novos. */
class ObserveClosedMonthsUseCase @Inject constructor(
    private val repository: MonthlyTotalRepository,
) {
    operator fun invoke(): Flow<Set<YearMonth>> = repository.observeClosedMonths()
}
