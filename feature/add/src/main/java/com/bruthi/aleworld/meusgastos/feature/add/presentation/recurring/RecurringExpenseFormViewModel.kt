package com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.category.ObserveCategoriesUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod.ObservePaymentMethodsUseCase
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringMode
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.DeleteRecurringExpenseUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.GetRecurringExpenseUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.SaveRecurringExpenseUseCase
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.toAmountText
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Cadastrar ou editar um gasto recorrente ([start]); salvar e excluir voltam para a lista
 * ([RecurringExpenseFormEvent.Done]).
 */
@HiltViewModel
class RecurringExpenseFormViewModel @Inject constructor(
    private val getRecurringExpense: GetRecurringExpenseUseCase,
    private val saveRecurringExpense: SaveRecurringExpenseUseCase,
    private val deleteRecurringExpense: DeleteRecurringExpenseUseCase,
    observeCategories: ObserveCategoriesUseCase,
    observePaymentMethods: ObservePaymentMethodsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecurringExpenseFormUiState())
    val uiState: StateFlow<RecurringExpenseFormUiState> = _uiState.asStateFlow()

    private val _events = Channel<RecurringExpenseFormEvent>(Channel.BUFFERED)
    val events: Flow<RecurringExpenseFormEvent> = _events.receiveAsFlow()

    init {
        // As opções acompanham as Configurações; a escolha vira o item com o mesmo nome.
        observeCategories()
            .onEach { categories ->
                _uiState.update { state ->
                    state.copy(
                        categories = categories,
                        category = state.category?.let { selected ->
                            categories.firstOrNull { it.name.equals(selected.name, ignoreCase = true) } ?: selected
                        },
                    )
                }
            }
            .launchIn(viewModelScope)

        observePaymentMethods()
            .onEach { paymentMethods ->
                _uiState.update { state ->
                    state.copy(
                        paymentMethods = paymentMethods,
                        paymentMethod = state.paymentMethod
                            ?.let { selected ->
                                paymentMethods.firstOrNull { it.name.equals(selected.name, ignoreCase = true) }
                                    ?: selected
                            }
                            ?: paymentMethods.firstOrNull().takeIf { state.isNew },
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    /** Abre o formulário: vazio ([id] null) ou com o gasto recorrente [id]. */
    fun start(id: Long?) {
        _uiState.update { state ->
            RecurringExpenseFormUiState(
                id = id ?: 0L,
                isLoading = id != null,
                categories = state.categories,
                paymentMethods = state.paymentMethods,
                paymentMethod = if (id == null) state.paymentMethods.firstOrNull() else null,
            )
        }
        if (id == null) return
        viewModelScope.launch {
            val recurring = getRecurringExpense(id)
            _uiState.update { state ->
                if (recurring == null) {
                    state.copy(isLoading = false, notFound = true)
                } else {
                    state.copy(
                        isLoading = false,
                        mode = recurring.mode,
                        dayText = recurring.dayOfMonth.toString(),
                        amountText = recurring.amount?.toAmountText().orEmpty(),
                        paymentMethod = state.paymentMethods
                            .firstOrNull { it.name.equals(recurring.paymentMethod.name, ignoreCase = true) }
                            ?: recurring.paymentMethod,
                        category = state.categories
                            .firstOrNull { it.name.equals(recurring.category.name, ignoreCase = true) }
                            ?: recurring.category,
                        place = recurring.place,
                        description = recurring.description,
                    )
                }
            }
        }
    }

    fun onModeChanged(mode: RecurringMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    /** Só dígitos, no máximo 2. */
    fun onDayChanged(text: String) {
        _uiState.update { it.copy(dayText = text.filter(Char::isDigit).take(2)) }
    }

    fun onAmountChanged(text: String) {
        _uiState.update { it.copy(amountText = text) }
    }

    fun onPaymentMethodChanged(method: PaymentMethod) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun onCategoryChanged(category: ExpenseCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun onPlaceChanged(place: String) {
        _uiState.update { it.copy(place = place) }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun onSaveClicked() {
        val state = _uiState.value
        if (state.isSaving || !state.isFormValid) return
        val day = state.day ?: return
        val paymentMethod = state.paymentMethod ?: return
        val category = state.category ?: return

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            saveRecurringExpense(
                RecurringExpense(
                    id = state.id,
                    dayOfMonth = day,
                    amount = state.amount,
                    paymentMethod = paymentMethod,
                    category = category,
                    place = state.place.trim(),
                    description = state.description.trim(),
                    mode = state.mode,
                ),
            )
            _uiState.update { it.copy(isSaving = false) }
            _events.send(RecurringExpenseFormEvent.Done)
        }
    }

    fun onDeleteClicked() {
        _uiState.update { it.copy(showDeleteConfirmation = true) }
    }

    fun onDeleteDismissed() {
        _uiState.update { it.copy(showDeleteConfirmation = false) }
    }

    fun onDeleteConfirmed() {
        val id = _uiState.value.id
        _uiState.update { it.copy(showDeleteConfirmation = false) }
        if (id == 0L) return
        viewModelScope.launch {
            deleteRecurringExpense(id)
            _events.send(RecurringExpenseFormEvent.Done)
        }
    }
}
