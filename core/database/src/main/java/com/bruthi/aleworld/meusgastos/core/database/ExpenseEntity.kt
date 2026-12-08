package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Linha de despesa persistida localmente. [date] é armazenada como epoch-day
 * e [amount] como string decimal (ex. "12.50") para evitar perda de precisão -
 * a conversão para os tipos de domínio (LocalDate/BigDecimal) acontece na
 * camada de mapeamento do repository.
 */
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val date: Long,
    val amount: String?,
    val paymentMethod: String?,
    val category: String,
    val place: String,
    val description: String,
    val synced: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)
