package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * Linha de despesa persistida localmente. [date] é gravada como texto "yyyy-MM-dd"
 * (ex.: "2026-12-10", ver [LocalDateConverter]) e [amount] como string decimal (ex.
 * "12.50") para evitar perda de precisão - a conversão do valor para BigDecimal acontece
 * na camada de mapeamento do repository.
 *
 * [reimbursementOfId] liga uma linha de ressarcimento ao gasto que a originou (chave
 * estrangeira para a própria tabela). Com ela, o ressarcimento fica sempre logo abaixo do
 * gasto original na lista e no mesmo mês dele, mesmo que a data do ressarcimento mude.
 *
 * [remoteId] é o ID da linha na planilha (coluna H, oculta): um número inteiro sequencial
 * dado pelo script, guardado como texto ("42"). Usado para editar o gasto. Fica null até o
 * gasto ser enviado (o envio devolve o ID) ou, nos sincronizados antes da coluna existir,
 * até a próxima leitura da aba. [editPending] marca um gasto já sincronizado que foi editado no
 * celular e ainda não teve a edição enviada à planilha.
 */
@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = ExpenseEntity::class,
            parentColumns = ["id"],
            childColumns = ["reimbursementOfId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("reimbursementOfId")],
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val date: LocalDate,
    val amount: String?,
    val paymentMethod: String?,
    val category: String,
    val place: String,
    val description: String,
    val synced: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    /** Id do gasto original, se esta for uma linha de ressarcimento. */
    val reimbursementOfId: Long? = null,
    val remoteId: String? = null,
    val editPending: Boolean = false,
)
