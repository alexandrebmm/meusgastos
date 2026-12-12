package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.model.PersonDebt
import kotlinx.coroutines.flow.Flow

/** Ressarcimentos ainda não recebidos, por pessoa. */
interface ReimbursementRepository {

    /**
     * Quanto cada pessoa deve, somando os ressarcimentos pendentes de todos os meses que
     * estão no celular; do maior total para o menor.
     */
    fun observePendingDebts(): Flow<List<PersonDebt>>
}
