package com.bruthi.aleworld.meusgastos.feature.details.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PersonDebt
import com.bruthi.aleworld.meusgastos.feature.details.domain.repository.ReimbursementRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Quem deve ressarcimentos e quanto ("A receber"), do maior total para o menor. */
class ObservePendingDebtsUseCase @Inject constructor(
    private val repository: ReimbursementRepository,
) {
    operator fun invoke(): Flow<List<PersonDebt>> = repository.observePendingDebts()
}
