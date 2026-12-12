package com.bruthi.aleworld.meusgastos.core.data.domain.repository

import com.bruthi.aleworld.meusgastos.core.data.mapper.budgetProgress
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.model.CategoryBudget
import java.math.BigDecimal
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

/** Orçamento mensal por Área (só no celular). */
interface BudgetRepository {

    /** Os limites definidos. */
    fun observeBudgets(): Flow<List<CategoryBudget>>

    /** Define o limite da Área [categoryName]; null (ou zero) tira o orçamento. */
    suspend fun setBudget(categoryName: String, monthlyLimit: BigDecimal?)

    /** Quanto cada Área com orçamento já gastou em [month], na ordem das Áreas. */
    fun observeBudgetProgress(month: YearMonth): Flow<List<BudgetProgress>>

    /** O progresso da Área [categoryName] em [month] agora; null se ela não tem orçamento. */
    suspend fun budgetProgress(categoryName: String, month: YearMonth): BudgetProgress?
}
