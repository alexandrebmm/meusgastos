package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Orçamento mensal de uma Área: [category] é o nome dela; [monthlyLimit] a string decimal ("400.00"). */
@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val category: String,
    val monthlyLimit: String,
)
