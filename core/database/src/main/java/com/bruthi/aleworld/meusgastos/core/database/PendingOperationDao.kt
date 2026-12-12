package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Fila de operações a enviar à planilha (ver [PendingOperationEntity]). */
@Dao
interface PendingOperationDao {

    @Insert
    suspend fun insert(operation: PendingOperationEntity): Long

    /** As que ainda vão ser enviadas, na ordem em que foram feitas. */
    @Query("SELECT * FROM pending_operations WHERE failed = 0 ORDER BY id ASC")
    suspend fun getPending(): List<PendingOperationEntity>

    @Query("SELECT COUNT(*) FROM pending_operations WHERE failed = 0")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM pending_operations WHERE failed = 0")
    suspend fun countPending(): Int

    /** As recusadas pela planilha, da mais recente para a mais antiga. */
    @Query("SELECT * FROM pending_operations WHERE failed = 1 ORDER BY id DESC")
    fun observeFailed(): Flow<List<PendingOperationEntity>>

    @Query("UPDATE pending_operations SET failed = 1, errorCode = :errorCode WHERE id IN (:ids)")
    suspend fun markFailed(ids: List<Long>, errorCode: String)

    @Query("DELETE FROM pending_operations WHERE id IN (:ids)")
    suspend fun delete(ids: List<Long>)

    /** "Tentar agora": as recusadas voltam para a fila. */
    @Query("UPDATE pending_operations SET failed = 0, errorCode = NULL WHERE failed = 1")
    suspend fun retryFailed()

    /** "Descartar": esquece as recusadas (a planilha volta a mandar na próxima leitura). */
    @Query("DELETE FROM pending_operations WHERE failed = 1")
    suspend fun deleteFailed()
}
