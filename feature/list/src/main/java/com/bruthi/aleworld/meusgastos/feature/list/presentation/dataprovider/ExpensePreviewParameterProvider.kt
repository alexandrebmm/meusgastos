package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.Expense
import java.math.BigDecimal
import java.time.LocalDate

/** Gastos de exemplo para os previews da tela "Listar". */
internal object SampleExpenses {
    val all: List<Expense> = listOf(
        Expense(
            id = 1,
            date = LocalDate.of(2026, 12, 2),
            amount = BigDecimal("12.50"),
            paymentMethod = DefaultPaymentMethods.REVOLUT,
            category = DefaultCategories.FOOD,
            place = "Pingo Doce",
            description = "Compras da semana",
            requiresReimbursement = false,
            reimbursementPerson = null,
        ),
        Expense(
            id = 2,
            date = LocalDate.of(2026, 12, 5),
            amount = BigDecimal("89.90"),
            paymentMethod = DefaultPaymentMethods.ACTIVOBANK,
            category = DefaultCategories.LEISURE,
            place = "Restaurante",
            description = "Jantar",
            requiresReimbursement = true,
            reimbursementPerson = "Thiago",
        ),
        Expense(
            id = 3,
            date = LocalDate.of(2026, 12, 5),
            amount = null,
            paymentMethod = null,
            category = DefaultCategories.LEISURE,
            place = "Ressarcimento Thiago",
            description = "Restaurante",
            requiresReimbursement = false,
            reimbursementPerson = null,
        ),
        Expense(
            id = 4,
            date = LocalDate.of(2026, 12, 8),
            amount = BigDecimal("22.86"),
            paymentMethod = DefaultPaymentMethods.COVERFLEX,
            category = DefaultCategories.TRANSPORT,
            place = "Uma loja com um nome bem comprido para testar a quebra de linha",
            description = "",
            requiresReimbursement = false,
            reimbursementPerson = null,
            // Ainda não enviado: aparece com a nuvem.
            isPendingSync = true,
        ),
    )
}

/** Gasto comum, linha de ressarcimento (sem preço e forma) e textos longos/vazios. */
class ExpensePreviewParameterProvider : PreviewParameterProvider<Expense> {
    override val values: Sequence<Expense> = sequenceOf(
        SampleExpenses.all[0],
        SampleExpenses.all[2],
        SampleExpenses.all[3],
    )
}
