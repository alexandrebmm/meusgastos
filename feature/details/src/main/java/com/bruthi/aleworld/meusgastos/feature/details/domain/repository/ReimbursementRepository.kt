package com.bruthi.aleworld.meusgastos.feature.details.domain.repository

import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PersonDebt
import java.math.BigDecimal
import kotlinx.coroutines.flow.Flow

/** Ressarcimentos ainda não recebidos, por pessoa. */
interface ReimbursementRepository {

    /**
     * Quanto cada pessoa deve, somando os ressarcimentos pendentes de todos os meses que
     * estão no celular; do maior total para o menor.
     */
    fun observePendingDebts(): Flow<List<PersonDebt>>

    /** Confirma quanto a pessoa deve em cada ressarcimento (id da linha → valor). */
    suspend fun setExpectedAmounts(amounts: Map<Long, BigDecimal>)
}
