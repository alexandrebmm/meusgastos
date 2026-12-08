package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.database.CredentialsDao
import com.bruthi.aleworld.meusgastos.core.database.CredentialsEntity
import com.bruthi.aleworld.meusgastos.core.model.Credentials
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptConfig
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementação com Room. Enquanto nada tiver sido salvo, vale o padrão: login vazio e,
 * como senha, o segredo do local.properties (o mesmo colocado em B3 na planilha).
 */
@Singleton
class RoomCredentialsRepository @Inject constructor(
    private val dao: CredentialsDao,
    private val appsScriptConfig: AppsScriptConfig,
) : CredentialsRepository {

    override val credentials: Flow<Credentials> = dao.observe().map { it.toCredentials() }

    override suspend fun updateLogin(login: String) {
        val current = dao.get().toCredentials()
        dao.upsert(CredentialsEntity(login = login.trim(), password = current.password))
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Boolean {
        val current = dao.get().toCredentials()
        if (currentPassword != current.password) return false
        dao.upsert(CredentialsEntity(login = current.login, password = newPassword))
        return true
    }

    private fun CredentialsEntity?.toCredentials(): Credentials =
        if (this != null) {
            Credentials(login = login, password = password)
        } else {
            Credentials(login = "", password = appsScriptConfig.sharedSecret)
        }
}
