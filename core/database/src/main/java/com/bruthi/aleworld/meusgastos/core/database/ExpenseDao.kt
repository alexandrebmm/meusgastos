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
     * Gastos do período entre [fromDay] e [toDay] (epoch-day), por data e, no mesmo dia,
     * por ordem de inclusão. Um ressarcimento ligado a um gasto ([ExpenseEntity.reimbursementOfId])
     * conta como do mês do gasto original e vem sempre logo abaixo dele, qualquer que seja
     * a sua própria data.
     */
    @Query(
        "SELECT e.* FROM expenses e LEFT JOIN expenses p ON e.reimbursementOfId = p.id " +
            "WHERE COALESCE(p.date, e.date) BETWEEN :fromDay AND :toDay " +
            "ORDER BY COALESCE(p.date, e.date) ASC, COALESCE(p.id, e.id) ASC, e.id ASC",
    )
    abstract fun observeBetween(fromDay: Long, toDay: Long): Flow<List<ExpenseEntity>>

    /**
     * Meses ("yyyy-MM") que têm pelo menos um gasto, do mais recente para o mais antigo. O
     * ressarcimento ligado conta no mês do gasto original. [ExpenseEntity.date] é
     * epoch-day, por isso a conversão para segundos (* 86400).
     */
    @Query(
        "SELECT DISTINCT strftime('%Y-%m', COALESCE(p.date, e.date) * 86400, 'unixepoch') AS month " +
            "FROM expenses e LEFT JOIN expenses p ON e.reimbursementOfId = p.id " +
            "ORDER BY month DESC",
    )
    abstract fun observeMonthsWithExpenses(): Flow<List<String>>

    /**
     * Mês ("yyyy-MM") e valor de cada gasto do celular, para somar os totais de cada mês. O
     * ressarcimento ligado conta no mês do gasto original, como em [observeBetween]. A
     * soma fica para o Kotlin (com BigDecimal), porque o SUM do SQLite usa ponto flutuante.
     */
    @Query(
        "SELECT strftime('%Y-%m', COALESCE(p.date, e.date) * 86400, 'unixepoch') AS month, " +
            "e.amount AS amount " +
            "FROM expenses e LEFT JOIN expenses p ON e.reimbursementOfId = p.id",
    )
    abstract fun observeMonthlyAmounts(): Flow<List<MonthlyAmountRow>>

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

    /**
     * Apaga os ressarcimentos já sincronizados ligados a gastos sincronizados do período
     * (mesmo que a data do ressarcimento seja de outro mês).
     */
    @Query(
        "DELETE FROM expenses WHERE synced = 1 AND reimbursementOfId IN (" +
            "SELECT id FROM expenses WHERE synced = 1 AND date BETWEEN :fromDay AND :toDay)",
    )
    abstract suspend fun deleteSyncedReimbursementsOfPeriod(fromDay: Long, toDay: Long)

    /** Apaga os gastos já sincronizados, não ligados, com data entre [fromDay] e [toDay]. */
    @Query(
        "DELETE FROM expenses WHERE synced = 1 AND reimbursementOfId IS NULL " +
            "AND date BETWEEN :fromDay AND :toDay",
    )
    abstract suspend fun deleteSyncedBetween(fromDay: Long, toDay: Long)

    /**
     * Substitui os gastos já sincronizados de um período (um mês) pelo conteúdo atual da
     * aba correspondente da planilha, numa única transação. Gastos ainda não enviados
     * (`synced = 0`) e gastos de outros meses nunca são apagados aqui.
     *
     * [fromSheet] vem na ordem da aba: cada linha de ressarcimento é ligada ao último gasto
     * comum inserido antes dela (o imediatamente acima na planilha).
     */
    @Transaction
    open suspend fun replaceSyncedBetween(fromDay: Long, toDay: Long, fromSheet: List<SyncedRow>) {
        deleteSyncedReimbursementsOfPeriod(fromDay, toDay)
        deleteSyncedBetween(fromDay, toDay)
        var lastOriginalId: Long? = null
        fromSheet.forEach { row ->
            if (row.isReimbursement) {
                insert(row.entity.copy(reimbursementOfId = lastOriginalId))
            } else {
                lastOriginalId = insert(row.entity)
            }
        }
    }
}
