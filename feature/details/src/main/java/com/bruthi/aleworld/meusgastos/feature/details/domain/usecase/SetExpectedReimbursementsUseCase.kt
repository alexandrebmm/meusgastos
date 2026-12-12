package com.bruthi.aleworld.meusgastos.feature.details.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.details.domain.repository.ReimbursementRepository
import java.math.BigDecimal
import javax.inject.Inject

/**
 * Confirma quanto a pessoa deve em cada ressarcimento (id da linha → valor, digitado
 * positivo; o repositório grava negativo).
 */
class SetExpectedReimbursementsUseCase @Inject constructor(
    private val repository: ReimbursementRepository,
) {
    suspend operator fun invoke(amounts: Map<Long, BigDecimal>) = repository.setExpectedAmounts(amounts)
}
