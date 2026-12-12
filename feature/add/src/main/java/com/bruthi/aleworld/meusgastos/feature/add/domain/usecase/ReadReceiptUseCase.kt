package com.bruthi.aleworld.meusgastos.feature.add.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.add.domain.model.ReceiptData
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.parseReceipt
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.ReceiptTextReader
import java.time.LocalDate
import javax.inject.Inject

/** Resultado de [ReadReceiptUseCase]. */
sealed interface ReceiptReadResult {
    /** Pelo menos um entre total, data e loja foi encontrado. */
    data class Success(val receipt: ReceiptData) : ReceiptReadResult

    /** Não deu para ler a foto, ou nada foi encontrado nela ([reason]). */
    data class Failure(val reason: ReceiptReadFailure) : ReceiptReadResult
}

/** Por que a leitura do recibo falhou. */
enum class ReceiptReadFailure {
    /** A foto não pôde ser aberta ou lida. */
    UNREADABLE,

    /** Nenhum entre total, data e loja foi encontrado. */
    NOTHING_FOUND,
}

/**
 * Lê a foto de um recibo (em [imageUri]) e encontra o total, a data e o nome da loja (ver
 * [parseReceipt]). Tudo no celular, sem internet.
 */
class ReadReceiptUseCase @Inject constructor(
    private val reader: ReceiptTextReader,
) {
    suspend operator fun invoke(imageUri: String, today: LocalDate = LocalDate.now()): ReceiptReadResult {
        val rows = reader.readRows(imageUri)
            ?: return ReceiptReadResult.Failure(ReceiptReadFailure.UNREADABLE)
        val receipt = parseReceipt(rows, today)
        return if (receipt.isEmpty) {
            ReceiptReadResult.Failure(ReceiptReadFailure.NOTHING_FOUND)
        } else {
            ReceiptReadResult.Success(receipt)
        }
    }
}
