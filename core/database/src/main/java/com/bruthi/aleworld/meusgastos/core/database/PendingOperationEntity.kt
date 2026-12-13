package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

/**
 * Uma operação feita no celular que ainda precisa ir para a planilha (fila de envio). O
 * `SheetsSyncWorker` processa a fila em ordem ([id]); com sucesso, a linha é apagada. Se a
 * planilha recusar de vez (ex.: a linha não existe mais), [failed] fica true e [errorCode]
 * guarda o motivo, até o usuário tentar de novo ou descartar.
 *
 * Os campos usados dependem de [type]:
 * - [TYPE_SETTLE_REIMBURSEMENT]: [sheetMonth] (nome da aba), [originalDate], [category],
 *   [place] e [description] (como a linha está na planilha, para achá-la), e o que gravar:
 *   [amount] (negativo, ex. "-3.25"), [paymentMethod] e [newDate];
 * - [TYPE_ADD_PAYMENT_METHOD] / [TYPE_REMOVE_PAYMENT_METHOD]: [name] da Forma (a lista
 *   inteira do celular é enviada; o nome serve para as mensagens);
 * - [TYPE_CLOSE_MONTH]: [sheetMonth] (nome da aba, ex.: "novembro/2026") e [name] (o mês,
 *   "yyyy-MM"), para finalizar o mês na planilha.
 */
@Entity(tableName = "pending_operations")
data class PendingOperationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val sheetMonth: String? = null,
    /** "yyyy-MM-dd". */
    val originalDate: String? = null,
    val category: String? = null,
    val place: String? = null,
    val description: String? = null,
    val amount: String? = null,
    val paymentMethod: String? = null,
    /** "yyyy-MM-dd". */
    val newDate: String? = null,
    val name: String? = null,
    val failed: Boolean = false,
    val errorCode: String? = null,
) {
    companion object {
        const val TYPE_SETTLE_REIMBURSEMENT = "SETTLE_REIMBURSEMENT"
        const val TYPE_ADD_PAYMENT_METHOD = "ADD_PAYMENT_METHOD"
        const val TYPE_REMOVE_PAYMENT_METHOD = "REMOVE_PAYMENT_METHOD"
        const val TYPE_CLOSE_MONTH = "CLOSE_MONTH"
    }
}
