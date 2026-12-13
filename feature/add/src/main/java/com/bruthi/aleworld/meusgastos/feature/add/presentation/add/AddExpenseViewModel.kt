package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.budget.GetBudgetProgressUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.category.ObserveCategoriesUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.AddExpenseUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod.ObservePaymentMethodsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.dueDate
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.FindDuplicateExpenseUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.ObserveClosedMonthsUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.ObservePlaceSuggestionsUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.ObserveRecurringPrefillUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.ReadReceiptUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.ReceiptReadFailure
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.ReceiptReadResult
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.TakeRecurringPrefillUseCase
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.toAmountText
import com.bruthi.aleworld.meusgastos.feature.add.presentation.receipt.receiptReadMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val addExpense: AddExpenseUseCase,
    private val findDuplicateExpense: FindDuplicateExpenseUseCase,
    observeCategories: ObserveCategoriesUseCase,
    observePaymentMethods: ObservePaymentMethodsUseCase,
    observePlaceSuggestions: ObservePlaceSuggestionsUseCase,
    observeRecurringPrefill: ObserveRecurringPrefillUseCase,
    private val takeRecurringPrefill: TakeRecurringPrefillUseCase,
    private val getBudgetProgress: GetBudgetProgressUseCase,
    private val observeHideAmounts: ObserveHideAmountsUseCase,
    private val readReceipt: ReadReceiptUseCase,
    observeClosedMonths: ObserveClosedMonthsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    private val _events = Channel<AddExpenseEvent>(Channel.BUFFERED)
    val events: Flow<AddExpenseEvent> = _events.receiveAsFlow()

    init {
        // As opções de Área acompanham a lista das Configurações. Se a Área escolhida for
        // removida (ou mudar de cor), a escolha é atualizada ou desfeita.
        observeCategories()
            .onEach { categories ->
                _uiState.update { state ->
                    state.copy(
                        categories = categories,
                        category = state.category?.let { selected ->
                            categories.firstOrNull { it.name == selected.name }
                        },
                    )
                }
            }
            .launchIn(viewModelScope)

        // O mesmo para as Formas. Sem Forma escolhida (ao abrir ou se a escolhida for
        // removida), vale a primeira da lista.
        observePaymentMethods()
            .onEach { paymentMethods ->
                _uiState.update { state ->
                    state.copy(
                        paymentMethods = paymentMethods,
                        paymentMethod = state.paymentMethod
                            ?.let { selected -> paymentMethods.firstOrNull { it.name == selected.name } }
                            ?: paymentMethods.firstOrNull(),
                    ).withReimbursementVisibility()
                }
            }
            .launchIn(viewModelScope)

        // Meses encerrados: uma Data num deles não pode ser salva.
        observeClosedMonths()
            .onEach { months -> _uiState.update { it.copy(closedMonths = months) } }
            .launchIn(viewModelScope)

        // Locais já usados, para as sugestões do campo Local.
        observePlaceSuggestions()
            .onEach { suggestions -> _uiState.update { it.copy(placeSuggestions = suggestions) } }
            .launchIn(viewModelScope)

        // Toque na notificação de lembrete de um gasto recorrente: preenche o formulário.
        observeRecurringPrefill()
            .filterNotNull()
            .onEach { id -> prefillFromRecurring(id) }
            .launchIn(viewModelScope)
    }

    /**
     * Preenche com o gasto recorrente [id]: a data dele neste mês, o valor (se tiver), Forma,
     * Área, Local e Descrição. O usuário confere e salva.
     */
    private suspend fun prefillFromRecurring(id: Long) {
        val recurring = takeRecurringPrefill(id) ?: return
        _uiState.update { state ->
            state.copy(
                date = recurring.dueDate(YearMonth.now()),
                amountText = recurring.amount?.toAmountText().orEmpty(),
                amountError = null,
                paymentMethod = state.paymentMethods
                    .firstOrNull { it.name.equals(recurring.paymentMethod.name, ignoreCase = true) }
                    ?: recurring.paymentMethod,
                paymentMethodError = null,
                category = state.categories
                    .firstOrNull { it.name.equals(recurring.category.name, ignoreCase = true) }
                    ?: recurring.category,
                categoryError = null,
                place = recurring.place,
                showPlaceSuggestions = false,
                description = recurring.description,
                requiresReimbursement = false,
            ).withReimbursementVisibility()
        }
    }

    /**
     * Foto do recibo escolhida ("Ler recibo"): lê o total, a data e a loja e preenche Valor,
     * Data e Local com o que encontrar (o resto fica como estava). Avisa o que foi lido.
     */
    fun onReceiptImagePicked(imageUri: String) {
        if (_uiState.value.isReadingReceipt) return
        _uiState.update { it.copy(isReadingReceipt = true) }
        viewModelScope.launch {
            val message = when (val result = readReceipt(imageUri)) {
                is ReceiptReadResult.Success -> {
                    val receipt = result.receipt
                    _uiState.update { state ->
                        state.copy(
                            amountText = receipt.total?.toAmountText() ?: state.amountText,
                            amountError = if (receipt.total != null) null else state.amountError,
                            date = receipt.date ?: state.date,
                            place = receipt.store ?: state.place,
                            showPlaceSuggestions = false,
                        )
                    }
                    receiptReadMessage(receipt)
                }
                is ReceiptReadResult.Failure -> result.reason.toUiText()
            }
            _uiState.update { it.copy(isReadingReceipt = false) }
            _events.send(AddExpenseEvent.ReceiptRead(message))
        }
    }

    fun onDateChanged(date: LocalDate) {
        _uiState.update { it.copy(date = date) }
    }

    fun onAmountChanged(text: String) {
        _uiState.update { it.copy(amountText = text, amountError = null) }
    }

    fun onPaymentMethodChanged(method: PaymentMethod) {
        _uiState.update { state ->
            state.copy(paymentMethod = method, paymentMethodError = null).withReimbursementVisibility()
        }
    }

    fun onRequiresReimbursementChanged(requiresReimbursement: Boolean) {
        _uiState.update { it.copy(requiresReimbursement = requiresReimbursement) }
    }

    fun onReimbursementPersonChanged(person: String) {
        _uiState.update { it.copy(reimbursementPerson = person) }
    }

    fun onCategoryChanged(category: ExpenseCategory) {
        _uiState.update { it.copy(category = category, categoryError = null) }
    }

    fun onPlaceChanged(place: String) {
        _uiState.update { it.copy(place = place, showPlaceSuggestions = true) }
    }

    /**
     * Sugestão de Local escolhida: preenche o Local e troca a Área e a Forma pelas que
     * costumam ser usadas com ele (as que a sugestão não tiver ficam como estão).
     */
    fun onPlaceSuggestionSelected(suggestion: PlaceSuggestion) {
        _uiState.update { state ->
            state.copy(
                place = suggestion.place,
                showPlaceSuggestions = false,
                category = suggestion.category
                    ?.let { suggested -> state.categories.firstOrNull { it.name == suggested.name } }
                    ?: state.category,
                categoryError = null,
                paymentMethod = suggestion.paymentMethod
                    ?.let { suggested -> state.paymentMethods.firstOrNull { it.name == suggested.name } }
                    ?: state.paymentMethod,
                paymentMethodError = null,
            ).withReimbursementVisibility()
        }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun onSaveClicked() {
        save(confirmedDuplicate = false)
    }

    /** "Salvar mesmo assim" no aviso de gasto repetido. */
    fun onDuplicateConfirmed() {
        _uiState.update { it.copy(duplicateWarning = null) }
        save(confirmedDuplicate = true)
    }

    /** "Cancelar" no aviso de gasto repetido: volta ao formulário como estava. */
    fun onDuplicateDismissed() {
        _uiState.update { it.copy(duplicateWarning = null) }
    }

    /**
     * Valida e grava. Sem [confirmedDuplicate], antes confere se já existe um gasto com a
     * mesma data, valor e Local ([FindDuplicateExpenseUseCase]); se existir, mostra o aviso
     * e não grava.
     */
    private fun save(confirmedDuplicate: Boolean) {
        val state = _uiState.value
        if (state.isSaving) return
        val amount = state.amountText.replace(',', '.').toBigDecimalOrNull()

        val amountError = if (amount == null || amount <= BigDecimal.ZERO) uiText(R.string.error_invalid_amount) else null
        val paymentMethodError = if (state.paymentMethod == null) uiText(R.string.error_select_payment_method) else null
        val categoryError = if (state.category == null) uiText(R.string.error_select_category) else null

        if (amountError != null || paymentMethodError != null || categoryError != null) {
            _uiState.update {
                it.copy(
                    amountError = amountError,
                    paymentMethodError = paymentMethodError,
                    categoryError = categoryError,
                )
            }
            return
        }
        // O botão só fica ativo com o formulário completo; isto é só uma salvaguarda.
        if (!state.isFormValid) return

        val expense = Expense(
            date = state.date,
            amount = amount!!,
            paymentMethod = state.paymentMethod!!,
            category = state.category!!,
            place = state.place.trim(),
            description = state.description.trim(),
            requiresReimbursement = state.requiresReimbursement,
            reimbursementPerson = state.reimbursementPerson,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            if (!confirmedDuplicate) {
                if (findDuplicateExpense(expense) != null) {
                    val message = duplicateWarningMessage(
                        expense = expense,
                        today = LocalDate.now(),
                        hideAmounts = observeHideAmounts().first(),
                    )
                    _uiState.update { it.copy(isSaving = false, duplicateWarning = message) }
                    return@launch
                }
            }
            addExpense(expense)
            // Limpa o gasto, mas mantém a Data e a Forma: quem lança vários gastos seguidos
            // costuma repetir as duas.
            _uiState.update {
                AddExpenseUiState(
                    date = it.date,
                    categories = it.categories,
                    paymentMethods = it.paymentMethods,
                    paymentMethod = it.paymentMethod ?: it.paymentMethods.firstOrNull(),
                    placeSuggestions = it.placeSuggestions,
                    closedMonths = it.closedMonths,
                ).withReimbursementVisibility()
            }
            // Área com orçamento: avisa a partir de 80% do limite do mês.
            val budgetWarning = getBudgetProgress(expense.category.name, YearMonth.from(expense.date))
                ?.let { budgetWarningMessage(it, observeHideAmounts().first()) }
            _events.send(AddExpenseEvent.Saved(budgetWarning = budgetWarning))
        }
    }

    /**
     * Com uma Forma que esconde o campo de ressarcimento (ex.: Thiago), ele volta ao estado
     * limpo.
     */
    private fun AddExpenseUiState.withReimbursementVisibility(): AddExpenseUiState =
        if (showsReimbursement) {
            this
        } else {
            copy(requiresReimbursement = false, reimbursementPerson = DEFAULT_REIMBURSEMENT_PERSON)
        }
}

/** Mensagem da falha ao ler o recibo. */
private fun ReceiptReadFailure.toUiText(): UiText = when (this) {
    ReceiptReadFailure.UNREADABLE -> uiText(R.string.receipt_unreadable)
    ReceiptReadFailure.NOTHING_FOUND -> uiText(R.string.receipt_nothing_found)
}
