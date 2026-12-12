package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Gasto recorrente (só no celular). [amount] é a string decimal (ex. "650.00") ou null;
 * [paymentMethod] e [category] são os nomes da Forma e da Área; [mode] é o nome do enum
 * `RecurringMode` ("AUTO" ou "REMIND"); [lastHandledMonth] é "yyyy-MM" (ex. "2026-12") ou
 * null.
 */
@Entity(tableName = "recurring_expenses")
data class RecurringExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dayOfMonth: Int,
    val amount: String?,
    val paymentMethod: String,
    val category: String,
    val place: String,
    val description: String,
    val mode: String,
    val lastHandledMonth: String?,
)
