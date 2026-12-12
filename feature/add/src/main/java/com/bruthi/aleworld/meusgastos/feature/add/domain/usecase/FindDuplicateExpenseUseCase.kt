package com.bruthi.aleworld.meusgastos.feature.add.domain.usecase

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.model.Expense
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Procura, entre os gastos do mês de [Expense.date] que estão no celular, um que pareça ser
 * o mesmo (ver [findDuplicateOf]). Null se não houver.
 */
class FindDuplicateExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {
    suspend operator fun invoke(expense: Expense): Expense? =
        repository.observeExpenses(YearMonth.from(expense.date)).first().findDuplicateOf(expense)
}

/**
 * Um gasto desta lista que parece ser o mesmo que [expense]: mesma data, mesmo valor e
 * mesmo Local (sem diferenciar maiúsculas nem espaços nas pontas). Null se não houver.
 */
fun List<Expense>.findDuplicateOf(expense: Expense): Expense? {
    val amount = expense.amount ?: return null
    val place = expense.place.trim()
    return firstOrNull { candidate ->
        candidate.date == expense.date &&
            candidate.amount?.compareTo(amount) == 0 &&
            candidate.place.trim().equals(place, ignoreCase = true)
    }
}
