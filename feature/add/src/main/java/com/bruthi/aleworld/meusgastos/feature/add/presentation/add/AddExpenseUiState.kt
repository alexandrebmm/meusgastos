package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import java.math.BigDecimal
import java.text.Normalizer
import java.time.LocalDate

data class AddExpenseUiState(
    val date: LocalDate = LocalDate.now(),
    val amountText: String = "",
    /** Forma escolhida; ao abrir, a primeira da lista das Configurações. */
    val paymentMethod: PaymentMethod? = null,
    /** Opções do campo Forma: as Formas do usuário (Configurações), na ordem da planilha. */
    val paymentMethods: List<PaymentMethod> = emptyList(),
    /** Checkbox "Requer ressarcimento?" (ainda sem uso além da tela). */
    val requiresReimbursement: Boolean = false,
    /** Campo "Quem?", exibido quando [requiresReimbursement] está marcado. */
    val reimbursementPerson: String = DEFAULT_REIMBURSEMENT_PERSON,
    /** Campo "Quanto devolve?": o valor que a pessoa deve, como o campo de valor guarda. */
    val reimbursementAmountText: String = "",
    val category: ExpenseCategory? = null,
    /** Opções do campo Área: as Áreas do usuário (Configurações), na ordem da planilha. */
    val categories: List<ExpenseCategory> = emptyList(),
    val place: String = "",
    /** Todos os Locais já usados (ver [matchingPlaceSuggestions]). */
    val placeSuggestions: List<PlaceSuggestion> = emptyList(),
    /**
     * true depois que o usuário digita no Local; false ao escolher uma sugestão (até ele
     * digitar de novo) e ao abrir um gasto para editar.
     */
    val showPlaceSuggestions: Boolean = false,
    val description: String = "",
    val amountError: UiText? = null,
    val paymentMethodError: UiText? = null,
    val categoryError: UiText? = null,
    val isSaving: Boolean = false,
    /**
     * Aviso de gasto repetido (mesma data, valor e Local de um já salvo) esperando a
     * confirmação; null sem aviso.
     */
    val duplicateWarning: UiText? = null,
    /** true enquanto a foto do recibo está sendo lida ("Ler recibo"). */
    val isReadingReceipt: Boolean = false,
) {
    /** true só quando todos os campos estão preenchidos; controla o botão "Salvar". */
    val isFormValid: Boolean
        get() = amountText.replace(',', '.').toBigDecimalOrNull()?.let { it > BigDecimal.ZERO } == true &&
            paymentMethod != null &&
            category != null &&
            place.isNotBlank() &&
            description.isNotBlank() &&
            isReimbursementValid

    /**
     * Com "Requer ressarcimento?" marcado (e visível), o "Quem?" precisa ter pelo menos
     * [MIN_REIMBURSEMENT_PERSON_LENGTH] caracteres, sem contar espaços nas pontas, e o
     * "Quanto devolve?" um valor de € 0,01 até o valor do gasto.
     */
    private val isReimbursementValid: Boolean
        get() = !showsReimbursement ||
            !requiresReimbursement ||
            (
                reimbursementPerson.trim().length >= MIN_REIMBURSEMENT_PERSON_LENGTH &&
                    reimbursementAmount != null &&
                    reimbursementAmountError == null
                )

    /** O valor do gasto, se for um número maior que zero. */
    val amount: BigDecimal?
        get() = amountText.replace(',', '.').toBigDecimalOrNull()?.takeIf { it > BigDecimal.ZERO }

    /** "Quanto devolve?", se for um número maior que zero. */
    val reimbursementAmount: BigDecimal?
        get() = reimbursementAmountText.replace(',', '.').toBigDecimalOrNull()?.takeIf { it > BigDecimal.ZERO }

    /** Erro do "Quanto devolve?": acima do valor do gasto. */
    val reimbursementAmountError: UiText?
        get() {
            val value = reimbursementAmount ?: return null
            val total = amount ?: return null
            return if (value > total) uiText(R.string.error_reimbursement_above_total, total.toEuroLabel()) else null
        }
}

/** Mínimo de caracteres no campo "Quem?" quando o ressarcimento está marcado. */
const val MIN_REIMBURSEMENT_PERSON_LENGTH = 2

/** Nome que já vem preenchido no campo "Quem?". */
const val DEFAULT_REIMBURSEMENT_PERSON = "Thiago"

/**
 * O campo "Requer ressarcimento?" não aparece quando a Forma está marcada como "Esconde
 * ressarcimento" nas Configurações (ex.: Thiago).
 */
val AddExpenseUiState.showsReimbursement: Boolean
    get() = paymentMethod?.hidesReimbursement != true

/**
 * Áreas exibidas no campo Área antes de "Ver mais", nesta ordem. As que não existirem na
 * lista do usuário (ex.: renomeadas nas Configurações) são ignoradas.
 */
val DEFAULT_VISIBLE_CATEGORY_NAMES = listOf("Alimentação", "Lazer", "Outro", "Moradia", "Transporte")

/** As Áreas de [DEFAULT_VISIBLE_CATEGORY_NAMES] que existem na lista do usuário. */
val AddExpenseUiState.shortcutCategories: List<ExpenseCategory>
    get() = DEFAULT_VISIBLE_CATEGORY_NAMES.mapNotNull { name ->
        categories.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }

/**
 * Todas as Áreas, com as de [shortcutCategories] primeiro: ao tocar em "Ver mais", as já
 * exibidas não mudam de lugar e as outras aparecem depois delas, na ordem da planilha.
 */
val AddExpenseUiState.orderedCategories: List<ExpenseCategory>
    get() {
        val shortcuts = shortcutCategories
        return shortcuts + categories.filterNot { it in shortcuts }
    }

/** Quantas Formas aparecem no campo Forma antes de "Ver mais". */
const val VISIBLE_PAYMENT_METHOD_COUNT = 3

/** As primeiras [VISIBLE_PAYMENT_METHOD_COUNT] Formas, na ordem da planilha. */
val AddExpenseUiState.shortcutPaymentMethods: List<PaymentMethod>
    get() = paymentMethods.take(VISIBLE_PAYMENT_METHOD_COUNT)

/** Máximo de sugestões de Local exibidas de uma vez. */
const val MAX_PLACE_SUGGESTIONS = 4

/**
 * Sugestões para o texto digitado no Local: os Locais que começam com ele primeiro, depois
 * os que só o contêm, cada grupo na ordem de [AddExpenseUiState.placeSuggestions] (mais
 * usados primeiro). Não diferencia maiúsculas nem acentos ("pingo" acha "Pingo Doce",
 * "acougue" acha "Açougue"). Vazio com o Local vazio, com [AddExpenseUiState.showPlaceSuggestions]
 * false ou quando a única sugestão é exatamente o que já está preenchido (Local, Área e
 * Forma iguais).
 */
val AddExpenseUiState.matchingPlaceSuggestions: List<PlaceSuggestion>
    get() {
        if (!showPlaceSuggestions) return emptyList()
        val query = place.normalizedForSearch()
        if (query.isEmpty()) return emptyList()

        val startsWith = placeSuggestions.filter { it.place.normalizedForSearch().startsWith(query) }
        val contains = placeSuggestions.filter {
            it !in startsWith && it.place.normalizedForSearch().contains(query)
        }
        val matches = (startsWith + contains).take(MAX_PLACE_SUGGESTIONS)

        val alreadyFilled = matches.singleOrNull()?.let { suggestion ->
            suggestion.place.normalizedForSearch() == query &&
                (suggestion.category?.let { it.name == category?.name } ?: true) &&
                (suggestion.paymentMethod?.let { it.name == paymentMethod?.name } ?: true)
        } == true
        return if (alreadyFilled) emptyList() else matches
    }

/** Sem acentos, em minúsculas e sem espaços nas pontas, para comparar na busca. */
private fun String.normalizedForSearch(): String =
    Normalizer.normalize(trim(), Normalizer.Form.NFD)
        .replace(DIACRITICS, "")
        .lowercase()

private val DIACRITICS = Regex("\\p{Mn}+")

sealed interface AddExpenseEvent {
    /**
     * Gasto salvo. [budgetWarning]: aviso de que a Área chegou a 80% do orçamento do mês
     * (ou passou dele); null sem aviso.
     */
    data class Saved(val budgetWarning: UiText? = null) : AddExpenseEvent

    /** Recibo lido (ou não): [message] diz o que foi preenchido e o que faltou. */
    data class ReceiptRead(val message: UiText) : AddExpenseEvent
}
