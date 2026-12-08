package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CredentialsDao {

    /** A linha única de credenciais, ou null enquanto nada tiver sido salvo. */
    @Query("SELECT * FROM credentials WHERE id = 0")
    fun observe(): Flow<CredentialsEntity?>

    @Query("SELECT * FROM credentials WHERE id = 0")
    suspend fun get(): CredentialsEntity?

    @Upsert
    suspend fun upsert(entity: CredentialsEntity)
}
