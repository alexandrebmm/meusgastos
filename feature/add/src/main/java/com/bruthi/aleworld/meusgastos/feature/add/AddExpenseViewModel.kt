package com.bruthi.aleworld.meusgastos.feature.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.BudgetRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CategoryRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PaymentMethodRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PlaceSuggestionRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.RecurringExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.data.recurring.RecurringPrefillRequests
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.PlaceSuggestion
import com.bruthi.aleworld.meusgastos.core.model.dueDate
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
    private val repository: ExpenseRepository,
    categoryRepository: CategoryRepository,
    paymentMethodRepository: PaymentMethodRepository,
    placeSuggestionRepository: PlaceSuggestionRepository,
    private val recurringExpenseRepository: RecurringExpenseRepository,
    private val prefillRequests: RecurringPrefillRequests,
    private val budgetRepository: BudgetRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    private val _events = Channel<AddExpenseEvent>(Channel.BUFFERED)
    val events: Flow<AddExpenseEvent> = _events.receiveAsFlow()

    init {
        // As opções de Área acompanham a lista das Configurações. Se a Área escolhida for
        // removida (ou mudar de cor), a escolha é atualizada ou desfeita.
        categoryRepository.observeCategories()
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
        paymentMethodRepository.observePaymentMethods()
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

        // Locais já usados, para as sugestões do campo Local.
        placeSuggestionRepository.observePlaceSuggestions()
            .onEach { suggestions -> _uiState.update { it.copy(placeSuggestions = suggestions) } }
            .launchIn(viewModelScope)

        // Toque na notificação de lembrete de um gasto recorrente: preenche o formulário.
        prefillRequests.pending
            .filterNotNull()
            .onEach { id -> prefillFromRecurring(id) }
            .launchIn(viewModelScope)
    }

    /**
     * Preenche com o gasto recorrente [id]: a data dele neste mês, o valor (se tiver), Forma,
     * Área, Local e Descrição. O usuário confere e salva.
     */
    private suspend fun prefillFromRecurring(id: Long) {
        val recurring = recurringExpenseRepository.getRecurringExpense(id)
        prefillRequests.consume(id)
        if (recurring == null) return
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

    fun onReimbursementAmountChanged(text: String) {
        _uiState.update { it.copy(reimbursementAmountText = text) }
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
     * mesma data, valor e Local ([findDuplicateOf]); se existir, mostra o aviso e não grava.
     */
    private fun save(confirmedDuplicate: Boolean) {
        val state = _uiState.value
        if (state.isSaving) return
        val amount = state.amountText.replace(',', '.').toBigDecimalOrNull()

        val amountError = if (amount == null || amount <= BigDecimal.ZERO) "Informe um valor válido" else null
        val paymentMethodError = if (state.paymentMethod == null) "Selecione a forma de pagamento" else null
        val categoryError = if (state.category == null) "Selecione a área" else null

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
            reimbursementAmount = state.reimbursementAmount
                .takeIf { state.requiresReimbursement && state.showsReimbursement },
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            if (!confirmedDuplicate) {
                val sameMonth = repository.observeExpenses(YearMonth.from(expense.date)).first()
                if (sameMonth.findDuplicateOf(expense) != null) {
                    val message = duplicateWarningMessage(
                        expense = expense,
                        today = LocalDate.now(),
                        hideAmounts = userPreferencesRepository.hideAmounts.first(),
                    )
                    _uiState.update { it.copy(isSaving = false, duplicateWarning = message) }
                    return@launch
                }
            }
            repository.addExpense(expense)
            // Limpa o gasto, mas mantém a Data e a Forma: quem lança vários gastos seguidos
            // costuma repetir as duas.
            _uiState.update {
                AddExpenseUiState(
                    date = it.date,
                    categories = it.categories,
                    paymentMethods = it.paymentMethods,
                    paymentMethod = it.paymentMethod ?: it.paymentMethods.firstOrNull(),
                    placeSuggestions = it.placeSuggestions,
                ).withReimbursementVisibility()
            }
            // Área com orçamento: avisa a partir de 80% do limite do mês.
            val budgetWarning = budgetRepository
                .budgetProgress(expense.category.name, YearMonth.from(expense.date))
                ?.let { budgetWarningMessage(it, userPreferencesRepository.hideAmounts.first()) }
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
