package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Login e senha do usuário. A tabela tem sempre no máximo uma linha, com
 * [id] = [CredentialsEntity.SINGLE_ROW_ID].
 */
@Entity(tableName = "credentials")
data class CredentialsEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val login: String,
    val password: String,
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}
