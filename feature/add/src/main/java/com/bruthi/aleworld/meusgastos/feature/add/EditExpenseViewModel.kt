package com.bruthi.aleworld.meusgastos.feature.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.model.EditExpenseResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CategoryRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PaymentMethodRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PlaceSuggestionRepository
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.PlaceSuggestion
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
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
 * Tela "Editar despesa": carrega o gasto ([start]), deixa alterar os mesmos campos da tela
 * de adicionar (a Data só dentro do mesmo mês) e grava com
 * [ExpenseRepository.editExpense]: no celular na hora e, se o gasto já estava na planilha,
 * lá na próxima sincronização (sem internet, a edição espera).
 */
@HiltViewModel
class EditExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    categoryRepository: CategoryRepository,
    paymentMethodRepository: PaymentMethodRepository,
    placeSuggestionRepository: PlaceSuggestionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditExpenseUiState())
    val uiState: StateFlow<EditExpenseUiState> = _uiState.asStateFlow()

    private val _events = Channel<EditExpenseEvent>(Channel.BUFFERED)
    val events: Flow<EditExpenseEvent> = _events.receiveAsFlow()

    private var expenseId: Long? = null

    init {
        // As opções acompanham as listas das Configurações; a escolha vira o item da lista
        // com o mesmo nome (com as cores atuais).
        categoryRepository.observeCategories()
            .onEach { categories ->
                updateForm { form ->
                    form.copy(
                        categories = categories,
                        category = form.category?.let { selected ->
                            categories.firstOrNull { it.name.equals(selected.name, ignoreCase = true) }
                                ?: selected
                        },
                    )
                }
            }
            .launchIn(viewModelScope)

        paymentMethodRepository.observePaymentMethods()
            .onEach { paymentMethods ->
                updateForm { form ->
                    form.copy(
                        paymentMethods = paymentMethods,
                        paymentMethod = form.paymentMethod?.let { selected ->
                            paymentMethods.firstOrNull { it.name.equals(selected.name, ignoreCase = true) }
                                ?: selected
                        },
                    )
                }
            }
            .launchIn(viewModelScope)

        placeSuggestionRepository.observePlaceSuggestions()
            .onEach { suggestions -> updateForm { it.copy(placeSuggestions = suggestions) } }
            .launchIn(viewModelScope)
    }

    /** Carrega o gasto [id] e preenche os campos. Chamado sempre que a tela abre. */
    fun start(id: Long) {
        expenseId = id
        _uiState.update { state ->
            EditExpenseUiState(
                form = AddExpenseUiState(
                    categories = state.form.categories,
                    paymentMethods = state.form.paymentMethods,
                    placeSuggestions = state.form.placeSuggestions,
                ),
            )
        }
        viewModelScope.launch {
            val expense = repository.getExpense(id)
            if (expense == null) {
                _uiState.update { it.copy(isLoading = false, notFound = true) }
                return@launch
            }
            _uiState.update { state ->
                val form = state.form
                state.copy(
                    isLoading = false,
                    month = YearMonth.from(expense.date),
                    form = form.copy(
                        date = expense.date,
                        // Ressarcimento é gravado negativo; o campo mostra o valor sem o sinal
                        // (ao salvar, o repositório põe o sinal de volta).
                        amountText = expense.amount?.abs()?.toAmountText().orEmpty(),
                        paymentMethod = expense.paymentMethod?.let { method ->
                            form.paymentMethods.firstOrNull { it.name.equals(method.name, ignoreCase = true) }
                                ?: method
                        },
                        category = form.categories
                            .firstOrNull { it.name.equals(expense.category.name, ignoreCase = true) }
                            ?: expense.category,
                        place = expense.place,
                        description = expense.description,
                    ),
                )
            }
        }
    }

    fun onDateChanged(date: LocalDate) {
        val month = _uiState.value.month
        if (month != null && YearMonth.from(date) != month) return
        updateForm { it.copy(date = date) }
    }

    fun onAmountChanged(text: String) {
        updateForm { it.copy(amountText = text, amountError = null) }
    }

    fun onPaymentMethodChanged(method: PaymentMethod) {
        updateForm { it.copy(paymentMethod = method, paymentMethodError = null) }
    }

    fun onCategoryChanged(category: ExpenseCategory) {
        updateForm { it.copy(category = category, categoryError = null) }
    }

    fun onPlaceChanged(place: String) {
        updateForm { it.copy(place = place, showPlaceSuggestions = true) }
    }

    /** Como na tela de adicionar: preenche o Local e usa a Área e a Forma da sugestão. */
    fun onPlaceSuggestionSelected(suggestion: PlaceSuggestion) {
        updateForm { form ->
            form.copy(
                place = suggestion.place,
                showPlaceSuggestions = false,
                category = suggestion.category
                    ?.let { suggested -> form.categories.firstOrNull { it.name == suggested.name } }
                    ?: form.category,
                categoryError = null,
                paymentMethod = suggestion.paymentMethod
                    ?.let { suggested -> form.paymentMethods.firstOrNull { it.name == suggested.name } }
                    ?: form.paymentMethod,
                paymentMethodError = null,
            )
        }
    }

    fun onDescriptionChanged(description: String) {
        updateForm { it.copy(description = description) }
    }

    /** "Salvar alterações": grava e, se der certo, avisa a tela para voltar. */
    fun onSaveClicked() {
        val id = expenseId ?: return
        val form = _uiState.value.form
        if (form.isSaving || !form.isFormValid) return
        val amount = form.amountText.replace(',', '.').toBigDecimalOrNull() ?: return
        val paymentMethod = form.paymentMethod ?: return
        val category = form.category ?: return

        updateForm { it.copy(isSaving = true) }
        viewModelScope.launch {
            val result = repository.editExpense(
                Expense(
                    id = id,
                    date = form.date,
                    amount = amount,
                    paymentMethod = paymentMethod,
                    category = category,
                    place = form.place.trim(),
                    description = form.description.trim(),
                    requiresReimbursement = false,
                    reimbursementPerson = null,
                ),
            )
            updateForm { it.copy(isSaving = false) }
            when (result) {
                EditExpenseResult.Success -> _events.send(EditExpenseEvent.Saved)
                is EditExpenseResult.Failure -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    /** A snackbar já exibiu [EditExpenseUiState.errorMessage]. */
    fun onMessageShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun updateForm(transform: (AddExpenseUiState) -> AddExpenseUiState) {
        _uiState.update { it.copy(form = transform(it.form)) }
    }
}

/** "1234,56": o valor como o campo de Valor guarda (vírgula, sem separador de milhar). */
internal fun BigDecimal.toAmountText(): String =
    setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',')
