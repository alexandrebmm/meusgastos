package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets")
    fun observeAll(): Flow<List<BudgetEntity>>

    @Upsert
    suspend fun upsert(entity: BudgetEntity)

    /** Remove o orçamento da Área [category] (sem diferenciar maiúsculas). */
    @Query("DELETE FROM budgets WHERE category = :category COLLATE NOCASE")
    suspend fun delete(category: String)
}
