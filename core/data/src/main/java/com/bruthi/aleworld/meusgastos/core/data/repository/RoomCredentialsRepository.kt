package com.bruthi.aleworld.meusgastos.core.data.repository

import android.util.Log
import com.bruthi.aleworld.meusgastos.core.data.di.IoDispatcher
import com.bruthi.aleworld.meusgastos.core.database.CredentialsDao
import com.bruthi.aleworld.meusgastos.core.database.CredentialsEntity
import com.bruthi.aleworld.meusgastos.core.model.Credentials
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptApiService
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptConfig
import com.bruthi.aleworld.meusgastos.core.network.dto.ChangePasswordRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_UNAUTHORIZED
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Implementação com Room. Enquanto nada tiver sido salvo, vale o padrão: login vazio e,
 * como senha, o segredo do local.properties (o mesmo colocado em B3 na planilha).
 */
@Singleton
class RoomCredentialsRepository @Inject constructor(
    private val dao: CredentialsDao,
    private val appsScriptConfig: AppsScriptConfig,
    private val appsScriptApiService: AppsScriptApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CredentialsRepository {

    override val credentials: Flow<Credentials> = dao.observe().map { it.toCredentials() }

    override suspend fun currentPassword(): String = dao.get().toCredentials().password

    override suspend fun updateLogin(login: String) {
        val current = dao.get().toCredentials()
        dao.upsert(CredentialsEntity(login = login.trim(), password = current.password))
    }

    /** A requisição e a gravação no Room rodam em [ioDispatcher]. */
    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
    ): ChangePasswordResult = withContext(ioDispatcher) {
        if (!appsScriptConfig.isConfigured) {
            return@withContext ChangePasswordResult.Failure(
                "A URL do Apps Script não está configurada no local.properties.",
            )
        }

        try {
            val response = appsScriptApiService.changePassword(
                ChangePasswordRequest(token = currentPassword, newPassword = newPassword),
            )
            when {
                response.ok -> {
                    val current = dao.get().toCredentials()
                    dao.upsert(CredentialsEntity(login = current.login, password = newPassword))
                    ChangePasswordResult.Success
                }
                response.code == ERROR_CODE_UNAUTHORIZED -> ChangePasswordResult.WrongCurrentPassword
                else -> ChangePasswordResult.Failure(
                    "A planilha recusou a alteração: ${response.error ?: "erro desconhecido"}",
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Falha de rede ao trocar a senha", e)
            ChangePasswordResult.Failure("Sem conexão com a planilha. Tente de novo.")
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao trocar a senha", e)
            ChangePasswordResult.Failure("Não foi possível alterar a senha na planilha.")
        }
    }

    private fun CredentialsEntity?.toCredentials(): Credentials =
        if (this != null) {
            Credentials(login = login, password = password)
        } else {
            Credentials(login = "", password = appsScriptConfig.sharedSecret)
        }

    private companion object {
        const val TAG = "CredentialsRepository"
    }
}
