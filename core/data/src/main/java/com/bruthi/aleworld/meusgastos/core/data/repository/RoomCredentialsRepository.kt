package com.bruthi.aleworld.meusgastos.core.data.repository

import android.util.Log
import com.bruthi.aleworld.meusgastos.core.data.di.IoDispatcher
import com.bruthi.aleworld.meusgastos.core.data.domain.model.ChangeLoginResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.ChangePasswordResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SetupCredentialsResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SignInResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.model.Credentials
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptApiService
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptConfig
import com.bruthi.aleworld.meusgastos.core.network.dto.ChangeLoginRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.ChangePasswordRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.CredentialsActionResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_ALREADY_CONFIGURED
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_UNAUTHORIZED
import com.bruthi.aleworld.meusgastos.core.network.dto.SetupCredentialsRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SignInRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.VerifyPasswordRequest
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Implementação com Room, por meio do [CredentialsStore] (senha cifrada com o Android
 * Keystore). Enquanto nada tiver sido salvo, login e senha são strings vazias. Toda requisição à planilha e a gravação no Room rodam em [ioDispatcher].
 */
@Singleton
class RoomCredentialsRepository @Inject constructor(
    private val store: CredentialsStore,
    private val appsScriptConfig: AppsScriptConfig,
    private val appsScriptApiService: AppsScriptApiService,
    private val expenseRepository: ExpenseRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CredentialsRepository {

    override val credentials: Flow<Credentials> = store.credentials

    override suspend fun currentPassword(): String = store.get().password

    override suspend fun updateLogin(login: String): ChangeLoginResult = withContext(ioDispatcher) {
        val newLogin = login.trim()
        val current = store.get()

        // Sem senha salva não há como se autenticar na planilha: só guarda no celular
        // (caso de quem está informando à mão as credenciais que já estão na planilha).
        if (!current.hasPassword) {
            store.saveLogin(newLogin)
            return@withContext ChangeLoginResult.Success
        }

        val outcome = callAppsScript {
            appsScriptApiService.changeLogin(
                ChangeLoginRequest(token = current.password, newLogin = newLogin),
            )
        }
        val response = when (outcome) {
            is CallOutcome.Error -> return@withContext ChangeLoginResult.Failure(outcome.error)
            is CallOutcome.Answered -> outcome.response
        }

        when {
            response.ok -> {
                store.saveLogin(newLogin)
                ChangeLoginResult.Success
            }
            response.code == ERROR_CODE_UNAUTHORIZED -> ChangeLoginResult.WrongPassword
            else -> ChangeLoginResult.Failure(response.refusal())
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
            is CallOutcome.Error -> return@withContext SetupCredentialsResult.Failure(outcome.error)
            is CallOutcome.Answered -> outcome.response
        }

        when {
            // A aba já existia, mas com o mesmo login e senha: só guarda no celular.
            response.ok && response.code == ERROR_CODE_ALREADY_CONFIGURED -> {
                store.save(login = login.trim(), password = password)
                expenseRepository.requestSync()
                SetupCredentialsResult.SignedIn
            }
            response.ok -> {
                store.save(login = login.trim(), password = password)
                // Com a senha configurada, os gastos pendentes já podem ir para a planilha.
                expenseRepository.requestSync()
                SetupCredentialsResult.Success
            }
            response.code == ERROR_CODE_ALREADY_CONFIGURED -> SetupCredentialsResult.AlreadyConfigured
            else -> SetupCredentialsResult.Failure(response.refusal())
        }
    }

    override suspend fun signIn(login: String, password: String): SignInResult =
        withContext(ioDispatcher) {
            val outcome = callAppsScript {
                appsScriptApiService.signIn(SignInRequest(login = login.trim(), password = password))
            }
            val response = when (outcome) {
                is CallOutcome.Error -> return@withContext SignInResult.Failure(outcome.error)
                is CallOutcome.Answered -> outcome.response
            }

            when {
                response.ok -> {
                    store.save(login = login.trim(), password = password)
                    // Com a senha salva, os gastos pendentes já podem ir para a planilha.
                    expenseRepository.requestSync()
                    SignInResult.Success
                }
                response.code == ERROR_CODE_UNAUTHORIZED -> SignInResult.WrongCredentials
                else -> SignInResult.Failure(response.refusal())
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
            is CallOutcome.Error -> return@withContext ChangePasswordResult.Failure(outcome.error)
            is CallOutcome.Answered -> outcome.response
        }

        when {
            response.ok -> {
                store.savePassword(newPassword)
                ChangePasswordResult.Success
            }
            response.code == ERROR_CODE_UNAUTHORIZED -> ChangePasswordResult.WrongCurrentPassword
            else -> ChangePasswordResult.Failure(response.refusal())
        }
    }

    override suspend fun useExistingPassword(password: String): ChangePasswordResult =
        withContext(ioDispatcher) {
            val outcome = callAppsScript {
                appsScriptApiService.verifyPassword(VerifyPasswordRequest(token = password))
            }
            val response = when (outcome) {
                is CallOutcome.Error -> return@withContext ChangePasswordResult.Failure(outcome.error)
                is CallOutcome.Answered -> outcome.response
            }

            when {
                response.ok -> {
                    store.savePassword(password)
                    expenseRepository.requestSync()
                    ChangePasswordResult.Success
                }
                response.code == ERROR_CODE_UNAUTHORIZED -> ChangePasswordResult.WrongCurrentPassword
                else -> ChangePasswordResult.Failure(response.refusal())
            }
        }

    /**
     * Faz a chamada à planilha tratando URL não configurada e erros de rede (ver
     * [toAppsScriptError]).
     */
    private suspend fun callAppsScript(
        call: suspend () -> CredentialsActionResponse,
    ): CallOutcome {
        if (!appsScriptConfig.isConfigured) {
            return CallOutcome.Error(AppError.MissingAppsScriptUrl)
        }
        return try {
            CallOutcome.Answered(call())
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            // Inclui a resposta em HTML (AppsScriptHtmlResponseException), com motivo próprio.
            Log.e(TAG, "Falha de rede ao falar com a planilha", e)
            CallOutcome.Error(e.toAppsScriptError())
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao falar com a planilha", e)
            CallOutcome.Error(e.toAppsScriptError())
        }
    }

    /** A planilha respondeu ([Answered], com ok true ou false) ou nem deu para falar com ela. */
    private sealed interface CallOutcome {
        data class Answered(val response: CredentialsActionResponse) : CallOutcome
        data class Error(val error: AppError) : CallOutcome
    }

    private fun CredentialsActionResponse.refusal(): AppError = AppError.SheetRejected(error)

    private companion object {
        const val TAG = "CredentialsRepository"
    }
}
