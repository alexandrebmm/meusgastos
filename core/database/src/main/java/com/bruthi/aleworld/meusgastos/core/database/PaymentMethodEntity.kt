package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Uma Forma, como está nas colunas F a J da aba Configurações da planilha (que manda na
 * lista). [name] é o texto gravado em [ExpenseEntity.paymentMethod]. Cores em ARGB
 * (0xFFRRGGBB). [position] guarda a ordem da planilha.
 */
@Entity(tableName = "payment_methods")
data class PaymentMethodEntity(
    @PrimaryKey val name: String,
    val backgroundColor: Long,
    val contentColor: Long,
    val acceptsReimbursement: Boolean,
    val hidesReimbursement: Boolean,
    val position: Int,
)
