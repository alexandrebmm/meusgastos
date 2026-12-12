package com.bruthi.aleworld.meusgastos.core.data.repository

import android.util.Log
import com.bruthi.aleworld.meusgastos.core.data.di.IoDispatcher
import com.bruthi.aleworld.meusgastos.core.data.domain.model.ConfigListChangeResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PaymentMethodRepository
import com.bruthi.aleworld.meusgastos.core.data.mapper.toDomain
import com.bruthi.aleworld.meusgastos.core.data.mapper.toEntity
import com.bruthi.aleworld.meusgastos.core.data.mapper.toPaymentMethodEntities
import com.bruthi.aleworld.meusgastos.core.data.mapper.toRemote
import com.bruthi.aleworld.meusgastos.core.database.PaymentMethodDao
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptApiService
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptConfig
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_PAYMENT_METHOD_IN_USE
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_UNAUTHORIZED
import com.bruthi.aleworld.meusgastos.core.network.dto.SetPaymentMethodsRequest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class RoomPaymentMethodRepository @Inject constructor(
    private val dao: PaymentMethodDao,
    private val credentialsRepository: CredentialsRepository,
    private val appsScriptApiService: AppsScriptApiService,
    private val appsScriptConfig: AppsScriptConfig,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PaymentMethodRepository {

    override fun observePaymentMethods(): Flow<List<PaymentMethod>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addPaymentMethod(paymentMethod: PaymentMethod): ConfigListChangeResult =
        withContext(ioDispatcher) {
            val name = paymentMethod.name.trim()
            if (name.isEmpty()) {
                return@withContext ConfigListChangeResult.Failure("Informe o nome da Forma.")
            }
            val current = dao.getAll().map { it.toDomain() }
            if (current.any { it.name.equals(name, ignoreCase = true) }) {
                return@withContext ConfigListChangeResult.Failure("Já existe uma Forma com esse nome.")
            }
            saveInSheet(current + paymentMethod.copy(name = name))
        }

    override suspend fun removePaymentMethod(name: String): ConfigListChangeResult =
        withContext(ioDispatcher) {
            // Primeiro o celular: gastos ainda não enviados também contam.
            if (dao.countExpensesWith(name) > 0) {
                return@withContext ConfigListChangeResult.InUse(listOf(name))
            }
            val current = dao.getAll().map { it.toDomain() }
            val remaining = current.filterNot { it.name.equals(name, ignoreCase = true) }
            if (remaining.isEmpty()) {
                return@withContext ConfigListChangeResult.Failure("É preciso ter pelo menos uma Forma.")
            }
            saveInSheet(remaining)
        }

    /**
     * Grava [paymentMethods] nas colunas F a J da planilha e, se ela aceitar, troca a lista
     * do celular pela que ficou gravada lá.
     */
    private suspend fun saveInSheet(paymentMethods: List<PaymentMethod>): ConfigListChangeResult {
        if (!appsScriptConfig.isConfigured) {
            return ConfigListChangeResult.Failure("Informe a URL do Apps Script nas Configurações.")
        }
        val password = credentialsRepository.currentPassword()
        if (password.isEmpty()) {
            return ConfigListChangeResult.Failure("Configure a senha da planilha nas Configurações.")
        }

        val response = try {
            appsScriptApiService.setPaymentMethods(
                SetPaymentMethodsRequest(
                    token = password,
                    paymentMethods = paymentMethods.map { it.toRemote() },
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao gravar as Formas na planilha", e)
            return ConfigListChangeResult.Failure(e.toAppsScriptErrorMessage())
        }

        return when {
            response.ok -> {
                val saved = response.paymentMethods?.toPaymentMethodEntities().orEmpty()
                    .ifEmpty { paymentMethods.mapIndexed { position, it -> it.toEntity(position) } }
                dao.replaceAll(saved)
                ConfigListChangeResult.Success
            }
            response.code == ERROR_CODE_PAYMENT_METHOD_IN_USE ->
                ConfigListChangeResult.InUse(response.inUse.orEmpty())
            response.code == ERROR_CODE_UNAUTHORIZED ->
                ConfigListChangeResult.Failure("A senha salva no app não confere com a da planilha.")
            else -> ConfigListChangeResult.Failure(
                "A planilha recusou a operação: ${response.error ?: "erro desconhecido"}",
            )
        }
    }

    private companion object {
        const val TAG = "PaymentMethodRepository"
    }
}
