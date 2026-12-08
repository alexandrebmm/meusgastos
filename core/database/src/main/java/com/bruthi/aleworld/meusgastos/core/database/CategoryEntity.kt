package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Uma Área, como está na coluna C da aba Configurações da planilha (que manda na lista).
 * [name] é o texto gravado em [ExpenseEntity.category]. Cores em ARGB (0xFFRRGGBB).
 * [position] guarda a ordem da planilha.
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val name: String,
    val backgroundColor: Long,
    val contentColor: Long,
    val position: Int,
)
