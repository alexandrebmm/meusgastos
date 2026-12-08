package com.bruthi.aleworld.meusgastos.core.data.repository

import android.util.Log
import com.bruthi.aleworld.meusgastos.core.data.di.IoDispatcher
import com.bruthi.aleworld.meusgastos.core.database.CredentialsDao
import com.bruthi.aleworld.meusgastos.core.database.CredentialsEntity
import com.bruthi.aleworld.meusgastos.core.model.Credentials
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptApiService
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptConfig
import com.bruthi.aleworld.meusgastos.core.network.dto.ChangeLoginRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.ChangePasswordRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.CredentialsActionResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_ALREADY_CONFIGURED
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_UNAUTHORIZED
import com.bruthi.aleworld.meusgastos.core.network.dto.SetupCredentialsRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.VerifyPasswordRequest
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Implementação com Room. Enquanto nada tiver sido salvo, login e senha são strings
 * vazias. Toda requisição à planilha e a gravação no Room rodam em [ioDispatcher].
 */
@Singleton
class RoomCredentialsRepository @Inject constructor(
    private val dao: CredentialsDao,
    private val appsScriptConfig: AppsScriptConfig,
    private val appsScriptApiService: AppsScriptApiService,
    private val expenseRepository: ExpenseRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CredentialsRepository {

    override val credentials: Flow<Credentials> = dao.observe().map { it.toCredentials() }

    override suspend fun currentPassword(): String = dao.get().toCredentials().password

    override suspend fun updateLogin(login: String): ChangeLoginResult = withContext(ioDispatcher) {
        val newLogin = login.trim()
        val current = dao.get().toCredentials()

        // Sem senha salva não há como se autenticar na planilha: só guarda no celular
        // (caso de quem está informando à mão as credenciais que já estão na planilha).
        if (!current.hasPassword) {
            dao.upsert(CredentialsEntity(login = newLogin, password = current.password))
            return@withContext ChangeLoginResult.Success
        }

        val outcome = callAppsScript {
            appsScriptApiService.changeLogin(
                ChangeLoginRequest(token = current.password, newLogin = newLogin),
            )
        }
        val response = when (outcome) {
            is CallOutcome.Error -> return@withContext ChangeLoginResult.Failure(outcome.message)
            is CallOutcome.Answered -> outcome.response
        }

        when {
            response.ok -> {
                dao.upsert(CredentialsEntity(login = newLogin, password = current.password))
                ChangeLoginResult.Success
            }
            response.code == ERROR_CODE_UNAUTHORIZED -> ChangeLoginResult.WrongPassword
            else -> ChangeLoginResult.Failure(response.refusalMessage())
        }
    }

    override suspend fun setupCredentials(
        login: String,
        password: String,
    ): SetupCredentialsResult = withContext(ioDispatcher) {
        val outcome = callAppsScript {
            appsScriptApiService.setupCredentials(
                SetupCredentialsRequest(login = login.trim(), password = password),
            )
        }
        val response = when (outcome) {
            is CallOutcome.Error -> return@withContext SetupCredentialsResult.Failure(outcome.message)
            is CallOutcome.Answered -> outcome.response
        }

        when {
            response.ok -> {
                dao.upsert(CredentialsEntity(login = login.trim(), password = password))
                // Com a senha configurada, os gastos pendentes já podem ir para a planilha.
                expenseRepository.requestSync()
                SetupCredentialsResult.Success
            }
            response.code == ERROR_CODE_ALREADY_CONFIGURED -> SetupCredentialsResult.AlreadyConfigured
            else -> SetupCredentialsResult.Failure(response.refusalMessage())
        }
    }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
    ): ChangePasswordResult = withContext(ioDispatcher) {
        val outcome = callAppsScript {
            appsScriptApiService.changePassword(
                ChangePasswordRequest(token = currentPassword, newPassword = newPassword),
            )
        }
        val response = when (outcome) {
            is CallOutcome.Error -> return@withContext ChangePasswordResult.Failure(outcome.message)
            is CallOutcome.Answered -> outcome.response
        }

        when {
            response.ok -> {
                savePassword(newPassword)
                ChangePasswordResult.Success
            }
            response.code == ERROR_CODE_UNAUTHORIZED -> ChangePasswordResult.WrongCurrentPassword
            else -> ChangePasswordResult.Failure(response.refusalMessage())
        }
    }

    override suspend fun useExistingPassword(password: String): ChangePasswordResult =
        withContext(ioDispatcher) {
            val outcome = callAppsScript {
                appsScriptApiService.verifyPassword(VerifyPasswordRequest(token = password))
            }
            val response = when (outcome) {
                is CallOutcome.Error -> return@withContext ChangePasswordResult.Failure(outcome.message)
                is CallOutcome.Answered -> outcome.response
            }

            when {
                response.ok -> {
                    savePassword(password)
                    expenseRepository.requestSync()
                    ChangePasswordResult.Success
                }
                response.code == ERROR_CODE_UNAUTHORIZED -> ChangePasswordResult.WrongCurrentPassword
                else -> ChangePasswordResult.Failure(response.refusalMessage())
            }
        }

    /**
     * Faz a chamada à planilha tratando URL não configurada e erros de rede (ver
     * [toAppsScriptErrorMessage]).
     */
    private suspend fun callAppsScript(
        call: suspend () -> CredentialsActionResponse,
    ): CallOutcome {
        if (!appsScriptConfig.isConfigured) {
            return CallOutcome.Error("Informe a URL do Apps Script nas Configurações.")
        }
        return try {
            CallOutcome.Answered(call())
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            // Inclui a resposta em HTML (AppsScriptHtmlResponseException), com mensagem própria.
            Log.e(TAG, "Falha de rede ao falar com a planilha", e)
            CallOutcome.Error(e.toAppsScriptErrorMessage())
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao falar com a planilha", e)
            CallOutcome.Error(e.toAppsScriptErrorMessage())
        }
    }

    /** A planilha respondeu ([Answered], com ok true ou false) ou nem deu para falar com ela. */
    private sealed interface CallOutcome {
        data class Answered(val response: CredentialsActionResponse) : CallOutcome
        data class Error(val message: String) : CallOutcome
    }

    private suspend fun savePassword(password: String) {
        val current = dao.get().toCredentials()
        dao.upsert(CredentialsEntity(login = current.login, password = password))
    }

    private fun CredentialsActionResponse.refusalMessage(): String =
        "A planilha recusou a operação: ${error ?: "erro desconhecido"}"

    private fun CredentialsEntity?.toCredentials(): Credentials =
        if (this != null) Credentials(login = login, password = password) else Credentials()

    private companion object {
        const val TAG = "CredentialsRepository"
    }
}
