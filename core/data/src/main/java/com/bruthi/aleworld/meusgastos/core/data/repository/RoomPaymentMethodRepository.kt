package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.data.di.IoDispatcher
import com.bruthi.aleworld.meusgastos.core.data.domain.model.ConfigListChangeResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PaymentMethodRepository
import com.bruthi.aleworld.meusgastos.core.data.mapper.toDomain
import com.bruthi.aleworld.meusgastos.core.data.mapper.toEntity
import com.bruthi.aleworld.meusgastos.core.database.PaymentMethodDao
import com.bruthi.aleworld.meusgastos.core.database.PendingOperationDao
import com.bruthi.aleworld.meusgastos.core.database.PendingOperationEntity
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Formas: offline-first. Adicionar e remover gravam no celular na hora e entram na fila de
 * envio; o `SheetsSyncWorker` grava a lista nas colunas F a J da aba Configurações quando
 * houver internet (e, se a planilha recusar, avisa).
 */
@Singleton
class RoomPaymentMethodRepository @Inject constructor(
    private val dao: PaymentMethodDao,
    private val pendingOperationDao: PendingOperationDao,
    private val expenseRepository: ExpenseRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PaymentMethodRepository {

    override fun observePaymentMethods(): Flow<List<PaymentMethod>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addPaymentMethod(paymentMethod: PaymentMethod): ConfigListChangeResult =
        withContext(ioDispatcher) {
            val name = paymentMethod.name.trim()
            if (name.isEmpty()) {
                return@withContext ConfigListChangeResult.Failure(AppError.EmptyPaymentMethodName)
            }
            val current = dao.getAll()
            if (current.any { it.name.equals(name, ignoreCase = true) }) {
                return@withContext ConfigListChangeResult.Failure(AppError.PaymentMethodAlreadyExists)
            }
            val position = (current.maxOfOrNull { it.position } ?: -1) + 1
            dao.insert(paymentMethod.copy(name = name).toEntity(position))
            enqueue(PendingOperationEntity.TYPE_ADD_PAYMENT_METHOD, name)
            ConfigListChangeResult.Success
        }

    override suspend fun removePaymentMethod(name: String): ConfigListChangeResult =
        withContext(ioDispatcher) {
            // Primeiro o celular: gastos ainda não enviados também contam. Os que só estão
            // na planilha são conferidos por ela no envio.
            if (dao.countExpensesWith(name) > 0) {
                return@withContext ConfigListChangeResult.InUse(listOf(name))
            }
            val current = dao.getAll()
            if (current.none { !it.name.equals(name, ignoreCase = true) }) {
                return@withContext ConfigListChangeResult.Failure(AppError.LastPaymentMethod)
            }
            dao.delete(name)
            enqueue(PendingOperationEntity.TYPE_REMOVE_PAYMENT_METHOD, name)
            ConfigListChangeResult.Success
        }

    /** Põe a mudança na fila e agenda o envio. */
    private suspend fun enqueue(type: String, name: String) {
        pendingOperationDao.insert(PendingOperationEntity(type = type, name = name))
        expenseRepository.requestSync()
    }
}
