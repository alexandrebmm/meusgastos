package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Login e senha do usuário. A tabela tem sempre no máximo uma linha, com
 * [id] = [CredentialsEntity.SINGLE_ROW_ID].
 *
 * [encryptedPassword] é a senha cifrada com uma chave do Android Keystore (ver
 * `CredentialsStore` no `:core:data`), no formato "v1:<IV>:<cifrado>". A coluna continua a
 * se chamar `password` para não precisar de migração; uma senha antiga, em texto puro, é
 * cifrada na primeira leitura.
 */
@Entity(tableName = "credentials")
data class CredentialsEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val login: String,
    @ColumnInfo(name = "password") val encryptedPassword: String,
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}
