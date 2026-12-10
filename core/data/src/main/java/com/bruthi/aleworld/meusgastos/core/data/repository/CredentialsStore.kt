package com.bruthi.aleworld.meusgastos.core.data.repository

import android.util.Log
import com.bruthi.aleworld.meusgastos.core.data.security.PasswordCipher
import com.bruthi.aleworld.meusgastos.core.database.CredentialsDao
import com.bruthi.aleworld.meusgastos.core.database.CredentialsEntity
import com.bruthi.aleworld.meusgastos.core.model.Credentials
import java.security.GeneralSecurityException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Login e senha no Room, com a senha cifrada por [PasswordCipher] (chave no Android
 * Keystore). Único lugar que lê ou grava a tabela de credenciais: quem usa recebe a senha
 * já decifrada.
 *
 * - Senha salva em texto puro por uma versão anterior do app: é cifrada e regravada na
 *   primeira leitura.
 * - Senha que não pode ser decifrada (ex.: banco restaurado de um backup noutro celular,
 *   sem a chave): é tratada como "sem senha salva", e o app pede a senha da planilha de novo
 *   nas Configurações.
 */
@Singleton
class CredentialsStore @Inject constructor(
    private val dao: CredentialsDao,
    private val cipher: PasswordCipher,
) {

    /** Credenciais salvas; strings vazias enquanto nada tiver sido configurado. */
    val credentials: Flow<Credentials> = dao.observe().map { it.toCredentials() }

    suspend fun get(): Credentials = dao.get().toCredentials()

    /** Grava login e senha (a senha cifrada; vazia continua vazia). */
    suspend fun save(login: String, password: String) {
        dao.upsert(CredentialsEntity(login = login, encryptedPassword = encryptOrEmpty(password)))
    }

    /** Troca só a senha, mantendo o login salvo. */
    suspend fun savePassword(password: String) {
        save(login = get().login, password = password)
    }

    /** Troca só o login, mantendo a senha salva (sem decifrar e cifrar de novo). */
    suspend fun saveLogin(login: String) {
        val current = dao.get()
        dao.upsert(CredentialsEntity(login = login, encryptedPassword = current?.encryptedPassword.orEmpty()))
    }

    private fun encryptOrEmpty(password: String): String =
        if (password.isEmpty()) "" else cipher.encrypt(password)

    private suspend fun CredentialsEntity?.toCredentials(): Credentials {
        if (this == null) return Credentials()
        return Credentials(login = login, password = readPassword(this))
    }

    private suspend fun readPassword(entity: CredentialsEntity): String {
        val stored = entity.encryptedPassword
        if (stored.isEmpty()) return ""
        if (!cipher.isEncrypted(stored)) {
            // Texto puro de uma versão anterior: cifra e regrava.
            try {
                dao.upsert(entity.copy(encryptedPassword = cipher.encrypt(stored)))
            } catch (e: GeneralSecurityException) {
                Log.e(TAG, "Não foi possível cifrar a senha salva", e)
            }
            return stored
        }
        return cipher.decrypt(stored) ?: run {
            Log.w(TAG, "Senha salva não pode ser decifrada; será pedida de novo")
            ""
        }
    }

    private companion object {
        const val TAG = "CredentialsStore"
    }
}
