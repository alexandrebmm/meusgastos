package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod

import com.bruthi.aleworld.meusgastos.core.data.domain.model.ConfigListChangeResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PaymentMethodRepository
import javax.inject.Inject

/** Remove uma Forma; recusada se algum gasto ainda a usar. */
class RemovePaymentMethodUseCase @Inject constructor(
    private val repository: PaymentMethodRepository,
) {
    suspend operator fun invoke(name: String): ConfigListChangeResult =
        repository.removePaymentMethod(name)
}
