package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ExpenseDao {

    @Insert
    abstract suspend fun insert(entity: ExpenseEntity): Long

    @Insert
    abstract suspend fun insertAll(entities: List<ExpenseEntity>)

    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    abstract fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE synced = 0 ORDER BY id ASC")
    abstract suspend fun getPendingSync(): List<ExpenseEntity>

    @Query("UPDATE expenses SET synced = 1 WHERE id = :id")
    abstract suspend fun markAsSynced(id: Long)

    /** Apaga os gastos já sincronizados com data (epoch-day) entre [fromDay] e [toDay]. */
    @Query("DELETE FROM expenses WHERE synced = 1 AND date BETWEEN :fromDay AND :toDay")
    abstract suspend fun deleteSyncedBetween(fromDay: Long, toDay: Long)

    /**
     * Substitui os gastos já sincronizados de um período (um mês) pelo conteúdo atual da
     * aba correspondente da planilha, numa única transação. Gastos ainda não enviados
     * (`synced = 0`) e gastos de outros meses nunca são apagados aqui.
     */
    @Transaction
    open suspend fun replaceSyncedBetween(fromDay: Long, toDay: Long, fromSheet: List<ExpenseEntity>) {
        deleteSyncedBetween(fromDay, toDay)
        insertAll(fromSheet)
    }
}
