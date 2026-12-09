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

    /**
     * Troca a lista de abas pela que veio da planilha ([months], "yyyy-MM"), mantendo o
     * total já trazido das abas que continuam lá.
     */
    @Transaction
    open suspend fun replaceMonths(months: List<String>) {
        deleteAllExcept(months)
        insertIfAbsent(months.map { SheetMonthEntity(month = it) })
    }

    @Query("DELETE FROM sheet_months WHERE month NOT IN (:months)")
    abstract suspend fun deleteAllExcept(months: List<String>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertIfAbsent(months: List<SheetMonthEntity>)

    /** Grava o total (célula B1) de [month]; cria a linha se ela ainda não existir. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(month: SheetMonthEntity)
}
