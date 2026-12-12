package com.bruthi.aleworld.meusgastos.core.data.domain.repository

import com.bruthi.aleworld.meusgastos.core.data.domain.model.ConfigListChangeResult
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import kotlinx.coroutines.flow.Flow

/**
 * Formas de pagamento. A lista manda na planilha (colunas F a J da aba Configurações):
 * adicionar e remover gravam primeiro lá (precisa de internet) e só depois no celular; a
 * sincronização também traz a lista da planilha, inclusive o que foi editado à mão.
 */
interface PaymentMethodRepository {

    /** Formas na ordem da planilha. Atualiza sozinho a cada mudança. */
    fun observePaymentMethods(): Flow<List<PaymentMethod>>

    /** Acrescenta [paymentMethod] no fim da lista. */
    suspend fun addPaymentMethod(paymentMethod: PaymentMethod): ConfigListChangeResult

    /** Remove a Forma [name]. Recusada se algum gasto (no celular ou na planilha) a usar. */
    suspend fun removePaymentMethod(name: String): ConfigListChangeResult
}
