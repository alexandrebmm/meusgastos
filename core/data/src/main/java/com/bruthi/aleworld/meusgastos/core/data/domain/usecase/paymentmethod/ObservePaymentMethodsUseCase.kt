package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PaymentMethodRepository
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Formas na ordem da planilha. Atualiza sozinho a cada mudança. */
class ObservePaymentMethodsUseCase @Inject constructor(
    private val repository: PaymentMethodRepository,
) {
    operator fun invoke(): Flow<List<PaymentMethod>> = repository.observePaymentMethods()
}
