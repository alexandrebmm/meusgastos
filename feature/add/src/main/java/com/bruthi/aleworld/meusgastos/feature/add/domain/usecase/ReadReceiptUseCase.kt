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

    /** [message] já pronta para exibir ao usuário. */
    data class Failure(val message: String) : ReceiptReadResult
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
            ?: return ReceiptReadResult.Failure("Não foi possível ler a foto. Tente de novo.")
        val receipt = parseReceipt(rows, today)
        return if (receipt.isEmpty) {
            ReceiptReadResult.Failure(
                "Não encontrei o total, a data nem a loja nessa foto. " +
                    "Tente uma foto mais nítida, com o recibo inteiro.",
            )
        } else {
            ReceiptReadResult.Success(receipt)
        }
    }
}
