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

    /**
     * Gastos com data (epoch-day) entre [fromDay] e [toDay], na ordem em que aparecem na
     * planilha: por data e, no mesmo dia, por ordem de inclusão.
     */
    @Query("SELECT * FROM expenses WHERE date BETWEEN :fromDay AND :toDay ORDER BY date ASC, id ASC")
    abstract fun observeBetween(fromDay: Long, toDay: Long): Flow<List<ExpenseEntity>>

    /**
     * Meses ("yyyy-MM") que têm pelo menos um gasto, do mais recente para o mais antigo.
     * [ExpenseEntity.date] é epoch-day, por isso a conversão para segundos (* 86400).
     */
    @Query(
        "SELECT DISTINCT strftime('%Y-%m', date * 86400, 'unixepoch') AS month " +
            "FROM expenses ORDER BY month DESC",
    )
    abstract fun observeMonthsWithExpenses(): Flow<List<String>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    abstract suspend fun getById(id: Long): ExpenseEntity?

    /** Marca um ressarcimento como ressarcido: nova data (epoch-day), preço e forma. */
    @Query(
        "UPDATE expenses SET date = :date, amount = :amount, paymentMethod = :paymentMethod " +
            "WHERE id = :id",
    )
    abstract suspend fun settle(id: Long, date: Long, amount: String, paymentMethod: String)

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
