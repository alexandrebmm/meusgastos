package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.BudgetRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CategoryRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.mapper.budgetProgress
import com.bruthi.aleworld.meusgastos.core.database.BudgetDao
import com.bruthi.aleworld.meusgastos.core.database.BudgetEntity
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.model.CategoryBudget
import java.math.BigDecimal
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class RoomBudgetRepository @Inject constructor(
    private val dao: BudgetDao,
    private val categoryRepository: CategoryRepository,
    private val expenseRepository: ExpenseRepository,
) : BudgetRepository {

    override fun observeBudgets(): Flow<List<CategoryBudget>> =
        dao.observeAll().map { entities ->
            entities.mapNotNull { entity ->
                entity.monthlyLimit.toBigDecimalOrNull()?.let { CategoryBudget(entity.category, it) }
            }
        }

    override suspend fun setBudget(categoryName: String, monthlyLimit: BigDecimal?) {
        if (monthlyLimit == null || monthlyLimit.signum() <= 0) {
            dao.delete(categoryName)
        } else {
            // Um só por Área: apaga uma grafia diferente (maiúsculas) antes de gravar.
            dao.delete(categoryName)
            dao.upsert(BudgetEntity(category = categoryName, monthlyLimit = monthlyLimit.toPlainString()))
        }
    }

    override fun observeBudgetProgress(month: YearMonth): Flow<List<BudgetProgress>> =
        combine(
            observeBudgets(),
            categoryRepository.observeCategories(),
            expenseRepository.observeExpenses(month),
        ) { budgets, categories, expenses -> budgetProgress(budgets, categories, expenses) }

    override suspend fun budgetProgress(categoryName: String, month: YearMonth): BudgetProgress? =
        observeBudgetProgress(month).first()
            .firstOrNull { it.category.name.equals(categoryName, ignoreCase = true) }
}
