package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ReimbursementRepository
import com.bruthi.aleworld.meusgastos.core.data.mapper.pendingDebts
import com.bruthi.aleworld.meusgastos.core.database.ExpenseDao
import com.bruthi.aleworld.meusgastos.core.model.PersonDebt
import java.math.BigDecimal
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomReimbursementRepository @Inject constructor(
    private val dao: ExpenseDao,
) : ReimbursementRepository {

    override fun observePendingDebts(): Flow<List<PersonDebt>> =
        dao.observeUnsettledRows().map { pendingDebts(it) }

    override suspend fun setExpectedAmounts(amounts: Map<Long, BigDecimal>) {
        // Gravado negativo, como todo valor de ressarcimento (digitado positivo).
        amounts.forEach { (id, amount) -> dao.setExpectedReimbursement(id, amount.abs().negate().toPlainString()) }
    }
}
