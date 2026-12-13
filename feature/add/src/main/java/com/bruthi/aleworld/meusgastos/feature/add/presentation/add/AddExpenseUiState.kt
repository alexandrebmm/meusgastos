package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import java.math.BigDecimal
import java.text.Normalizer
import java.time.LocalDate
import java.time.YearMonth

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
    /** Meses encerrados (finalizados na tela "Detalhes"): não aceitam gastos novos. */
    val closedMonths: Set<YearMonth> = emptySet(),
) {
    /** Erro da Data: o mês dela está encerrado. */
    val dateError: UiText?
        get() = if (YearMonth.from(date) in closedMonths) uiText(R.string.error_date_in_closed_month) else null

    /** true só quando todos os campos estão preenchidos; controla o botão "Salvar". */
    val isFormValid: Boolean
        get() = amountText.replace(',', '.').toBigDecimalOrNull()?.let { it > BigDecimal.ZERO } == true &&
            paymentMethod != null &&
            category != null &&
            place.isNotBlank() &&
            description.isNotBlank() &&
            dateError == null &&
            isReimbursementValid

    /**
     * Com "Requer ressarcimento?" marcado (e visível), o "Quem?" precisa ter pelo menos
     * [MIN_REIMBURSEMENT_PERSON_LENGTH] caracteres, sem contar espaços nas pontas.
     */
    private val isReimbursementValid: Boolean
        get() = !showsReimbursement ||
            !requiresReimbursement ||
            reimbursementPerson.trim().length >= MIN_REIMBURSEMENT_PERSON_LENGTH

    /** O valor do gasto, se for um número maior que zero. */
    val amount: BigDecimal?
        get() = amountText.replace(',', '.').toBigDecimalOrNull()?.takeIf { it > BigDecimal.ZERO }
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
val DEFAULT_VISIBLE_CATEGORY_NAMES = listOf("Alimentação", "Moradia", "Transporte")

/** As Áreas de [DEFAULT_VISIBLE_CATEGORY_NAMES] que existem na lista do usuário. */
val AddExpenseUiState.shortcutCategories: List<ExpenseCategory>
    get() = DEFAULT_VISIBLE_CATEGORY_NAMES.mapNotNull { name ->
        categories.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }

/**
 * As Áreas exibidas com a lista recolhida: sempre no máximo
 * [DEFAULT_VISIBLE_CATEGORY_NAMES].size. Com uma Área escolhida fora de
 * [shortcutCategories], ela ocupa o lugar da última (ex.: Alimentação, Moradia e Lazer, em
 * vez de Transporte).
 */
val AddExpenseUiState.collapsedCategories: List<ExpenseCategory>
    get() {
        val shortcuts = shortcutCategories
        val chosen = category?.takeIf { it !in shortcuts } ?: return shortcuts
        return shortcuts.take(DEFAULT_VISIBLE_CATEGORY_NAMES.size - 1) + chosen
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

/**
 * As Formas exibidas com a lista recolhida: sempre no máximo [VISIBLE_PAYMENT_METHOD_COUNT].
 * Com uma Forma escolhida fora de [shortcutPaymentMethods], ela ocupa o lugar da última
 * (ex.: ActivoBank, Revolut e Montepio, em vez de Coverflex).
 */
val AddExpenseUiState.collapsedPaymentMethods: List<PaymentMethod>
    get() {
        val shortcuts = shortcutPaymentMethods
        val chosen = paymentMethod?.takeIf { it !in shortcuts } ?: return shortcuts
        return shortcuts.take(VISIBLE_PAYMENT_METHOD_COUNT - 1) + chosen
    }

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
