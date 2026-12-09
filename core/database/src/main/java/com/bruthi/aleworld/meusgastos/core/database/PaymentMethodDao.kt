package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PaymentMethodDao {

    /** Formas na ordem da planilha. Atualiza sozinho a cada mudança. */
    @Query("SELECT * FROM payment_methods ORDER BY position")
    abstract fun observeAll(): Flow<List<PaymentMethodEntity>>

    @Query("SELECT * FROM payment_methods ORDER BY position")
    abstract suspend fun getAll(): List<PaymentMethodEntity>

    /** Quantos gastos do celular usam a Forma [name] (sem diferenciar maiúsculas). */
    @Query("SELECT COUNT(*) FROM expenses WHERE paymentMethod = :name COLLATE NOCASE")
    abstract suspend fun countExpensesWith(name: String): Int

    /** Troca a lista inteira pela da planilha. */
    @Transaction
    open suspend fun replaceAll(paymentMethods: List<PaymentMethodEntity>) {
        deleteAll()
        insertAll(paymentMethods)
    }

    @Query("DELETE FROM payment_methods")
    abstract suspend fun deleteAll()

    @Insert
    abstract suspend fun insertAll(paymentMethods: List<PaymentMethodEntity>)
}
