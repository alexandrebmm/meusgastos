package com.bruthi.aleworld.meusgastos.feature.add.presentation.edit

import com.bruthi.aleworld.meusgastos.core.data.domain.model.ConfigListChangeResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.EditExpenseResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SettleReimbursementResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncStatus
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CategoryRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PaymentMethodRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.category.ObserveCategoriesUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.EditExpenseUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.GetExpenseUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod.ObservePaymentMethodsUseCase
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.PlaceSuggestionRepository
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.ObservePlaceSuggestionsUseCase
import com.bruthi.aleworld.meusgastos.feature.add.presentation.add.matchingPlaceSuggestions
import com.bruthi.aleworld.meusgastos.feature.add.resolveForTest
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EditExpenseViewModelTest {

    private class FakeExpenseRepository(private val stored: Expense?) : ExpenseRepository {
        val edited = mutableListOf<Expense>()
        var editResult: EditExpenseResult = EditExpenseResult.Success

        override suspend fun addExpense(expense: Expense) = Unit

        override suspend fun settleReimbursement(
            expenseId: Long,
            amount: BigDecimal,
            paymentMethod: PaymentMethod,
        ): SettleReimbursementResult = SettleReimbursementResult.Success

        override suspend fun getExpense(id: Long): Expense? = stored?.takeIf { it.id == id }

        override suspend fun editExpense(expense: Expense): EditExpenseResult {
            edited += expense
            return editResult
        }

        override fun observeExpenses(month: YearMonth): Flow<List<Expense>> = flowOf(emptyList())

        override val isSyncing: Flow<Boolean> = flowOf(false)

        override val syncStatus: Flow<SyncStatus> = flowOf(SyncStatus())

        override fun observeMonthsWithExpenses(): Flow<List<YearMonth>> = flowOf(emptyList())

        override fun requestSync(month: YearMonth) = Unit
        override suspend fun retryFailedOperations() = Unit
        override suspend fun discardFailedOperations() = Unit
    }

    private class FakeCategoryRepository : CategoryRepository {
        override fun observeCategories(): Flow<List<ExpenseCategory>> = flowOf(DefaultCategories.all)

        override suspend fun addCategory(
            name: String,
            backgroundColor: Long,
            contentColor: Long,
        ): ConfigListChangeResult = ConfigListChangeResult.Success

        override suspend fun removeCategory(name: String): ConfigListChangeResult =
            ConfigListChangeResult.Success
    }

    private class FakePaymentMethodRepository : PaymentMethodRepository {
        override fun observePaymentMethods(): Flow<List<PaymentMethod>> =
            flowOf(DefaultPaymentMethods.all)

        override suspend fun addPaymentMethod(paymentMethod: PaymentMethod): ConfigListChangeResult =
            ConfigListChangeResult.Success

        override suspend fun removePaymentMethod(name: String): ConfigListChangeResult =
            ConfigListChangeResult.Success
    }


    private class FakePlaceSuggestionRepository(
        private val suggestions: List<PlaceSuggestion> = emptyList(),
    ) : PlaceSuggestionRepository {
        override fun observePlaceSuggestions(): Flow<List<PlaceSuggestion>> = flowOf(suggestions)
    }

    private val stored = Expense(
        id = 7L,
        date = LocalDate.of(2026, 11, 20),
        amount = BigDecimal("13.5"),
        paymentMethod = DefaultPaymentMethods.REVOLUT,
        category = DefaultCategories.FOOD,
        place = "Pingo Doce",
        description = "Compras",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )

    private lateinit var repository: FakeExpenseRepository
    private lateinit var viewModel: EditExpenseViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeExpenseRepository(stored)
        viewModel = EditExpenseViewModel(
            getExpense = GetExpenseUseCase(repository),
            editExpense = EditExpenseUseCase(repository),
            observeCategories = ObserveCategoriesUseCase(FakeCategoryRepository()),
            observePaymentMethods = ObservePaymentMethodsUseCase(FakePaymentMethodRepository()),
            observePlaceSuggestions = ObservePlaceSuggestionsUseCase(FakePlaceSuggestionRepository(
                listOf(
                    PlaceSuggestion(
                        place = "Pingo Doce",
                        category = DefaultCategories.FOOD,
                        paymentMethod = DefaultPaymentMethods.REVOLUT,
                        useCount = 3,
                        lastUsed = LocalDate.of(2026, 11, 20),
                    ),
                ),
            )),
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `start fills the form with the expense`() {
        viewModel.start(7L)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(YearMonth.of(2026, 11), state.month)
        assertEquals("13,50", state.form.amountText)
        assertEquals(DefaultPaymentMethods.REVOLUT, state.form.paymentMethod)
        assertEquals(DefaultCategories.FOOD, state.form.category)
        assertEquals("Pingo Doce", state.form.place)
        assertTrue(state.form.isFormValid)
    }

    @Test
    fun `unknown expense shows not found`() {
        viewModel.start(99L)

        assertTrue(viewModel.uiState.value.notFound)
    }

    @Test
    fun `date outside the expense month is ignored`() {
        viewModel.start(7L)

        viewModel.onDateChanged(LocalDate.of(2026, 12, 1))
        assertEquals(LocalDate.of(2026, 11, 20), viewModel.uiState.value.form.date)

        viewModel.onDateChanged(LocalDate.of(2026, 11, 3))
        assertEquals(LocalDate.of(2026, 11, 3), viewModel.uiState.value.form.date)
    }

    @Test
    fun `saving sends the edited expense with the same id`() {
        viewModel.start(7L)
        viewModel.onAmountChanged("20,00")
        viewModel.onPlaceChanged("Continente")

        viewModel.onSaveClicked()

        val edited = repository.edited.single()
        assertEquals(7L, edited.id)
        assertEquals(BigDecimal("20.00"), edited.amount)
        assertEquals("Continente", edited.place)
    }

    @Test
    fun `failure is shown as a message`() {
        repository.editResult = EditExpenseResult.Failure(AppError.MissingSheetRowId)
        viewModel.start(7L)

        viewModel.onSaveClicked()

        assertEquals(
            "Este gasto ainda não tem a identificação da planilha. Aguarde a sincronização do mês " +
                "(com internet) e tente de novo.",
            viewModel.uiState.value.errorMessage?.resolveForTest(),
        )
    }

    @Test
    fun `opening an expense does not show place suggestions until the place is typed`() {
        viewModel.start(7L)

        assertTrue(viewModel.uiState.value.form.matchingPlaceSuggestions.isEmpty())

        viewModel.onPlaceChanged("Pingo")

        assertEquals(
            listOf("Pingo Doce"),
            viewModel.uiState.value.form.matchingPlaceSuggestions.map { it.place },
        )
    }
}
