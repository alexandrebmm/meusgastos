package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class SheetMonthDao {

    /** Abas de mês conhecidas da planilha. Atualiza sozinho a cada mudança. */
    @Query("SELECT * FROM sheet_months")
    abstract fun observeAll(): Flow<List<SheetMonthEntity>>

    /** Meses ("yyyy-MM") encerrados. Atualiza sozinho a cada mudança. */
    @Query("SELECT month FROM sheet_months WHERE closed = 1")
    abstract fun observeClosedMonths(): Flow<List<String>>

    /** true se [month] ("yyyy-MM") está encerrado. */
    @Query("SELECT EXISTS(SELECT 1 FROM sheet_months WHERE month = :month AND closed = 1)")
    abstract suspend fun isClosed(month: String): Boolean

    /**
     * Troca a lista de abas pela que veio da planilha ([months], "yyyy-MM"), mantendo o
     * total já trazido das abas que continuam lá. Com [closed] (os meses encerrados), as
     * marcações de encerrado passam a ser exatamente essas; null não mexe nelas.
     */
    @Transaction
    open suspend fun replaceMonths(months: List<String>, closed: List<String>? = null) {
        deleteAllExcept(months)
        insertIfAbsent(months.map { SheetMonthEntity(month = it) })
        if (closed != null) setClosedMonths(closed)
    }

    @Query("DELETE FROM sheet_months WHERE month NOT IN (:months)")
    abstract suspend fun deleteAllExcept(months: List<String>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertIfAbsent(months: List<SheetMonthEntity>)

    /** Marca como encerrados só os meses de [closed]; os demais deixam de ser. */
    @Query("UPDATE sheet_months SET closed = CASE WHEN month IN (:closed) THEN 1 ELSE 0 END")
    abstract suspend fun setClosedMonths(closed: List<String>)

    @Query("UPDATE sheet_months SET total = :total WHERE month = :month")
    abstract suspend fun updateTotal(month: String, total: String?)

    @Query("UPDATE sheet_months SET closed = :closed WHERE month = :month")
    abstract suspend fun updateClosed(month: String, closed: Boolean)

    /** Grava o total (célula B1) de [month]; cria a linha se ela ainda não existir. */
    @Transaction
    open suspend fun setTotal(month: String, total: String?) {
        insertIfAbsent(listOf(SheetMonthEntity(month = month)))
        updateTotal(month, total)
    }

    /** Marca [month] como encerrado ou não; cria a linha se ela ainda não existir. */
    @Transaction
    open suspend fun setClosed(month: String, closed: Boolean) {
        insertIfAbsent(listOf(SheetMonthEntity(month = month)))
        updateClosed(month, closed)
    }
}
