package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod

import com.bruthi.aleworld.meusgastos.core.data.domain.model.ConfigListChangeResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PaymentMethodRepository
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import javax.inject.Inject

/** Acrescenta uma Forma no fim da lista (primeiro na planilha, depois no celular). */
class AddPaymentMethodUseCase @Inject constructor(
    private val repository: PaymentMethodRepository,
) {
    suspend operator fun invoke(paymentMethod: PaymentMethod): ConfigListChangeResult =
        repository.addPaymentMethod(paymentMethod)
}
