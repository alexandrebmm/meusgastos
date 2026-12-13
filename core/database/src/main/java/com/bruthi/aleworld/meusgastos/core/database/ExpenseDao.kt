package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
abstract class ExpenseDao {

    @Insert
    abstract suspend fun insert(entity: ExpenseEntity): Long

    @Insert
    abstract suspend fun insertAll(entities: List<ExpenseEntity>)

    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    abstract fun observeAll(): Flow<List<ExpenseEntity>>

    /**
     * Gastos do período entre [fromDate] e [toDate] (inclusive), por data e, no mesmo dia,
     * por ordem de inclusão. Um ressarcimento ligado a um gasto ([ExpenseEntity.reimbursementOfId])
     * conta como do mês do gasto original e vem sempre logo abaixo dele, qualquer que seja
     * a sua própria data.
     */
    @Query(
        "SELECT e.* FROM expenses e LEFT JOIN expenses p ON e.reimbursementOfId = p.id " +
            "WHERE COALESCE(p.date, e.date) BETWEEN :fromDate AND :toDate " +
            "ORDER BY COALESCE(p.date, e.date) ASC, COALESCE(p.id, e.id) ASC, e.id ASC",
    )
    abstract fun observeBetween(fromDate: LocalDate, toDate: LocalDate): Flow<List<ExpenseEntity>>

    /**
     * Meses ("yyyy-MM") que têm pelo menos um gasto, do mais recente para o mais antigo. O
     * ressarcimento ligado conta no mês do gasto original. [ExpenseEntity.date] é
     * "yyyy-MM-dd", então o mês são os 7 primeiros caracteres.
     */
    @Query(
        "SELECT DISTINCT substr(COALESCE(p.date, e.date), 1, 7) AS month " +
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
        "SELECT substr(COALESCE(p.date, e.date), 1, 7) AS month, " +
            "e.amount AS amount " +
            "FROM expenses e LEFT JOIN expenses p ON e.reimbursementOfId = p.id",
    )
    abstract fun observeMonthlyAmounts(): Flow<List<MonthlyAmountRow>>

    /**
     * Local, Área, Forma e data dos gastos com Local preenchido, do mais recente para o mais
     * antigo, para as sugestões de Local. As linhas de ressarcimento ligadas a um gasto ficam
     * de fora (as outras são filtradas pelo Local, no Kotlin).
     */
    @Query(
        "SELECT place, category, paymentMethod, date FROM expenses " +
            "WHERE reimbursementOfId IS NULL AND TRIM(place) <> '' " +
            "ORDER BY date DESC, id DESC",
    )
    abstract fun observePlaceUsages(): Flow<List<PlaceUsageRow>>

    /**
     * Linhas sem valor (os ressarcimentos ainda não recebidos estão entre elas) e, se a
     * linha estiver ligada a um gasto, o valor, a data e o Local dele. Quem é ressarcimento
     * é decidido pelo Local, no Kotlin.
     */
    @Query(
        "SELECT r.id AS id, r.place AS place, r.description AS description, r.date AS date, " +
            "p.amount AS originalAmount, p.date AS originalDate, p.place AS originalPlace, " +
            "r.expectedReimbursement AS expectedAmount " +
            "FROM expenses r LEFT JOIN expenses p ON r.reimbursementOfId = p.id " +
            "WHERE r.amount IS NULL OR TRIM(r.amount) = ''",
    )
    abstract fun observeUnsettledRows(): Flow<List<PendingReimbursementRow>>

    /** Confirma quanto a pessoa deve no ressarcimento [id] (string decimal). */
    @Query("UPDATE expenses SET expectedReimbursement = :amount WHERE id = :id")
    abstract suspend fun setExpectedReimbursement(id: Long, amount: String)

    /**
     * Valores a devolver já confirmados das linhas que estão na planilha, para não se
     * perderem quando a sincronização troca as linhas do mês ([replaceSyncedBetween]).
     */
    @Query(
        "SELECT remoteId, expectedReimbursement FROM expenses " +
            "WHERE remoteId IS NOT NULL AND expectedReimbursement IS NOT NULL",
    )
    abstract suspend fun getExpectedReimbursements(): List<ExpectedReimbursementRow>

    @Query("SELECT * FROM expenses WHERE id = :id")
    abstract suspend fun getById(id: Long): ExpenseEntity?

    /** Marca um ressarcimento como ressarcido: nova data, preço e forma. */
    @Query(
        "UPDATE expenses SET date = :date, amount = :amount, paymentMethod = :paymentMethod " +
            "WHERE id = :id",
    )
    abstract suspend fun settle(id: Long, date: LocalDate, amount: String, paymentMethod: String)

    /**
     * Grava a edição de um gasto. Se ele já estava na planilha (`synced = 1`), fica marcado
     * com [ExpenseEntity.editPending] até a edição ser enviada; se ainda não tinha sido
     * enviado, vai para a planilha já editado, no envio normal.
     */
    @Query(
        "UPDATE expenses SET date = :date, amount = :amount, paymentMethod = :paymentMethod, " +
            "category = :category, place = :place, description = :description, " +
            "editPending = CASE WHEN synced = 1 THEN 1 ELSE editPending END WHERE id = :id",
    )
    abstract suspend fun updateEdited(
        id: Long,
        date: LocalDate,
        amount: String?,
        paymentMethod: String?,
        category: String,
        place: String,
        description: String,
    )

    /** Gastos já sincronizados com edição ainda não enviada à planilha. */
    @Query("SELECT * FROM expenses WHERE synced = 1 AND editPending = 1 ORDER BY id ASC")
    abstract suspend fun getPendingEdits(): List<ExpenseEntity>

    @Query("UPDATE expenses SET reimbursementOfId = :originalId WHERE id = :id")
    abstract suspend fun setReimbursementOf(id: Long, originalId: Long?)

    @Query("UPDATE expenses SET editPending = 0 WHERE id = :id")
    abstract suspend fun markEditSent(id: Long)

    /** Quantos gastos (novos ou editados) ainda não foram enviados à planilha. */
    @Query("SELECT COUNT(*) FROM expenses WHERE synced = 0 OR editPending = 1")
    abstract fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM expenses WHERE synced = 0 OR editPending = 1")
    abstract suspend fun countPending(): Int

    /**
     * Quantos gastos do período (o ressarcimento ligado conta no mês do gasto original)
     * estão no celular.
     */
    @Query(
        "SELECT COUNT(*) FROM expenses e LEFT JOIN expenses p ON e.reimbursementOfId = p.id " +
            "WHERE COALESCE(p.date, e.date) BETWEEN :fromDate AND :toDate",
    )
    abstract suspend fun countBetween(fromDate: LocalDate, toDate: LocalDate): Int

    /** Quantos gastos do período ainda não foram enviados (novos ou editados). */
    @Query(
        "SELECT COUNT(*) FROM expenses e LEFT JOIN expenses p ON e.reimbursementOfId = p.id " +
            "WHERE (e.synced = 0 OR e.editPending = 1) " +
            "AND COALESCE(p.date, e.date) BETWEEN :fromDate AND :toDate",
    )
    abstract suspend fun countPendingBetween(fromDate: LocalDate, toDate: LocalDate): Int

    /**
     * Quantos ressarcimentos do período ainda não foram recebidos: Local começando com
     * [placePattern] (ex.: "ressarcimento%", sem diferenciar maiúsculas) e sem valor.
     */
    @Query(
        "SELECT COUNT(*) FROM expenses e LEFT JOIN expenses p ON e.reimbursementOfId = p.id " +
            "WHERE TRIM(e.place) LIKE :placePattern " +
            "AND (e.amount IS NULL OR TRIM(e.amount) = '') " +
            "AND COALESCE(p.date, e.date) BETWEEN :fromDate AND :toDate",
    )
    abstract suspend fun countUnsettledReimbursementsBetween(
        fromDate: LocalDate,
        toDate: LocalDate,
        placePattern: String,
    ): Int

    @Query("SELECT * FROM expenses WHERE synced = 0 ORDER BY id ASC")
    abstract suspend fun getPendingSync(): List<ExpenseEntity>

    /** Gasto enviado: passa a sincronizado, com o ID que a planilha deu à linha (se veio). */
    @Query("UPDATE expenses SET synced = 1, remoteId = COALESCE(:remoteId, remoteId) WHERE id = :id")
    abstract suspend fun markAsSynced(id: Long, remoteId: String?)

    /**
     * Apaga os ressarcimentos já sincronizados ligados a gastos sincronizados do período
     * (mesmo que a data do ressarcimento seja de outro mês). Os com edição pendente ficam.
     */
    @Query(
        "DELETE FROM expenses WHERE synced = 1 AND editPending = 0 AND reimbursementOfId IN (" +
            "SELECT id FROM expenses WHERE synced = 1 AND date BETWEEN :fromDate AND :toDate)",
    )
    abstract suspend fun deleteSyncedReimbursementsOfPeriod(fromDate: LocalDate, toDate: LocalDate)

    /**
     * Apaga os gastos já sincronizados, não ligados, com data entre [fromDate] e [toDate]. Os
     * com edição pendente ficam.
     */
    @Query(
        "DELETE FROM expenses WHERE synced = 1 AND editPending = 0 AND reimbursementOfId IS NULL " +
            "AND date BETWEEN :fromDate AND :toDate",
    )
    abstract suspend fun deleteSyncedBetween(fromDate: LocalDate, toDate: LocalDate)

    /**
     * Substitui os gastos já sincronizados de um período (um mês) pelo conteúdo atual da
     * aba correspondente da planilha, numa única transação. Gastos ainda não enviados
     * (`synced = 0`) e gastos de outros meses nunca são apagados aqui.
     *
     * [fromSheet] vem na ordem da aba: cada linha de ressarcimento é ligada ao último gasto
     * comum inserido antes dela (o imediatamente acima na planilha).
     *
     * Gastos com edição ainda não enviada ([ExpenseEntity.editPending]) não são apagados, e
     * a versão da planilha deles (mesmo ID) é ignorada: a edição do celular vale até ser
     * enviada. Um ressarcimento logo abaixo de um deles continua ligado a ele.
     */
    @Transaction
    open suspend fun replaceSyncedBetween(
        fromDate: LocalDate,
        toDate: LocalDate,
        fromSheet: List<SyncedRow>,
    ) {
        val pendingEdits = getPendingEdits()
            .mapNotNull { entity -> entity.remoteId?.let { it to entity.id } }
            .toMap()
        // O valor a devolver só existe no celular: passa para a linha nova (mesmo ID).
        val expected = getExpectedReimbursements().associate { it.remoteId to it.expectedReimbursement }
        deleteSyncedReimbursementsOfPeriod(fromDate, toDate)
        deleteSyncedBetween(fromDate, toDate)
        var lastOriginalId: Long? = null
        fromSheet.forEach { row ->
            val keptId = row.entity.remoteId?.let(pendingEdits::get)
            when {
                // Ressarcimento mantido: o gasto de cima foi apagado e inserido de novo
                // (novo id), então a ligação é refeita.
                keptId != null && row.isReimbursement -> setReimbursementOf(keptId, lastOriginalId)
                keptId != null -> lastOriginalId = keptId
                row.isReimbursement -> insert(
                    row.entity.copy(
                        reimbursementOfId = lastOriginalId,
                        expectedReimbursement = row.entity.remoteId?.let(expected::get),
                    ),
                )
                else -> lastOriginalId = insert(row.entity)
            }
        }
    }
}
