package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Meses com pelo menos um gasto no celular, do mais recente para o mais antigo. */
class ObserveMonthsWithExpensesUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {
    operator fun invoke(): Flow<List<YearMonth>> = repository.observeMonthsWithExpenses()
}
