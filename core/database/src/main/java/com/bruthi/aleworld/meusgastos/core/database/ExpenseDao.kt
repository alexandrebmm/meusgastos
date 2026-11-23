package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert
    suspend fun insert(entity: ExpenseEntity): Long

    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE synced = 0 ORDER BY id ASC")
    suspend fun getPendingSync(): List<ExpenseEntity>

    @Query("UPDATE expenses SET synced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: Long)
}
