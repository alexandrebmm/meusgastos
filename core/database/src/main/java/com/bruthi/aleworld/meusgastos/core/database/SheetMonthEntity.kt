package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Uma aba de mês que existe na planilha. [month] é "yyyy-MM". [total] é o valor da célula
 * B1 da aba (texto decimal, ex.: "1234.56"), trazido só quando o usuário toca em
 * "Sincronizar" na tela "Detalhes"; null até lá.
 *
 * [closed]: o mês foi finalizado ("encerrado") na tela "Detalhes" ou na planilha. Fica só
 * para consulta: sem gastos novos nem edições.
 */
@Entity(tableName = "sheet_months")
data class SheetMonthEntity(
    @PrimaryKey val month: String,
    val total: String? = null,
    @ColumnInfo(defaultValue = "0") val closed: Boolean = false,
)
