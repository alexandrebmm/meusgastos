package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringExpenseDao {

    /** Todos, pelo dia do mês e depois pelo Local. */
    @Query("SELECT * FROM recurring_expenses ORDER BY dayOfMonth, place COLLATE NOCASE")
    fun observeAll(): Flow<List<RecurringExpenseEntity>>

    @Query("SELECT * FROM recurring_expenses ORDER BY dayOfMonth, place COLLATE NOCASE")
    suspend fun getAll(): List<RecurringExpenseEntity>

    @Query("SELECT * FROM recurring_expenses WHERE id = :id")
    suspend fun getById(id: Long): RecurringExpenseEntity?

    /** Grava um novo e devolve o id dele. */
    @Insert
    suspend fun insert(entity: RecurringExpenseEntity): Long

    @Update
    suspend fun update(entity: RecurringExpenseEntity)

    @Query("DELETE FROM recurring_expenses WHERE id = :id")
    suspend fun delete(id: Long)

    /** Marca o mês [month] ("yyyy-MM") como já lançado/lembrado. */
    @Query("UPDATE recurring_expenses SET lastHandledMonth = :month WHERE id = :id")
    suspend fun setLastHandledMonth(id: Long, month: String)
}
