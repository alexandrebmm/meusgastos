package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import com.bruthi.aleworld.meusgastos.core.data.domain.model.AppsScriptUrl
import com.bruthi.aleworld.meusgastos.core.data.domain.model.CloseMonthResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.ConfigListChangeResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.EditExpenseResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SettleReimbursementResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SheetReadResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncStatus
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.BudgetRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CategoryRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PaymentMethodRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.budget.GetBudgetProgressUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.category.ObserveCategoriesUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.AddExpenseUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod.ObservePaymentMethodsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.model.CategoryBudget
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.MonthlyTotal
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringMode
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.PlaceSuggestionRepository
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.ReceiptTextReader
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringExpenseRepository
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringPrefillRequests
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.FindDuplicateExpenseUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.ObserveClosedMonthsUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.ObservePlaceSuggestionsUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.ObserveRecurringPrefillUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.ReadReceiptUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.TakeRecurringPrefillUseCase
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.findDuplicateOf
import com.bruthi.aleworld.meusgastos.feature.add.resolveForTest
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddExpenseViewModelTest {

    private class FakeExpenseRepository : ExpenseRepository {
        val added = mutableListOf<Expense>()
        override suspend fun addExpense(expense: Expense) {
            added += expense
        }

        override fun requestSync(month: YearMonth) = Unit
        override suspend fun retryFailedOperations() = Unit
        override suspend fun discardFailedOperations() = Unit

        override fun observeExpenses(month: YearMonth): Flow<List<Expense>> =
            flowOf(added.filter { YearMonth.from(it.date) == month })

        override val isSyncing: Flow<Boolean> = flowOf(false)

        override val syncStatus: Flow<SyncStatus> = flowOf(SyncStatus())

        override suspend fun settleReimbursement(
            expenseId: Long,
            amount: BigDecimal,
            paymentMethod: PaymentMethod,
        ): SettleReimbursementResult = SettleReimbursementResult.Success

        override fun observeMonthsWithExpenses(): Flow<List<YearMonth>> = flowOf(emptyList())

        override suspend fun getExpense(id: Long): Expense? = added.firstOrNull { it.id == id }

        override suspend fun editExpense(expense: Expense): EditExpenseResult = EditExpenseResult.Success
    }

    /** Só os meses encerrados importam aqui. */
    private class FakeMonthlyTotalRepository : MonthlyTotalRepository {
        val closedMonths = MutableStateFlow<Set<YearMonth>>(emptySet())
        override fun observeMonthlyTotals(): Flow<List<MonthlyTotal>> = emptyFlow()
        override suspend fun refreshSheetMonths(): SheetReadResult = SheetReadResult.Success
        override suspend fun syncSheetTotal(month: YearMonth): SheetReadResult = SheetReadResult.Success
        override fun observeClosedMonths(): Flow<Set<YearMonth>> = closedMonths
        override suspend fun closeMonth(month: YearMonth, currentMonth: YearMonth): CloseMonthResult =
            CloseMonthResult.Success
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

    private class FakeRecurringExpenseRepository(
        private val stored: List<RecurringExpense>,
    ) : RecurringExpenseRepository {
        override fun observeRecurringExpenses(): Flow<List<RecurringExpense>> = flowOf(stored)

        override suspend fun getRecurringExpense(id: Long): RecurringExpense? = stored.firstOrNull { it.id == id }

        override suspend fun saveRecurringExpense(recurringExpense: RecurringExpense) = Unit

        override suspend fun deleteRecurringExpense(id: Long) = Unit

        override suspend fun processDue(today: LocalDate): List<RecurringExpense> = emptyList()
    }

    private val internet = RecurringExpense(
        id = 4L,
        dayOfMonth = 8,
        amount = BigDecimal("35.99"),
        paymentMethod = DefaultPaymentMethods.REVOLUT,
        category = DefaultCategories.COMMUNICATION,
        place = "MEO",
        description = "Internet",
        mode = RecurringMode.REMIND,
    )

    private val prefillRequests = RecurringPrefillRequests()

    /** Orçamento só de Alimentação: € 100, já com [spentBefore] gastos antes do novo. */
    private class FakeBudgetRepository(private val spentBefore: BigDecimal) : BudgetRepository {
        val added = mutableListOf<BigDecimal>()

        override fun observeBudgets(): Flow<List<CategoryBudget>> = emptyFlow()

        override suspend fun setBudget(categoryName: String, monthlyLimit: BigDecimal?) = Unit

        override fun observeBudgetProgress(month: YearMonth): Flow<List<BudgetProgress>> = emptyFlow()

        override suspend fun budgetProgress(categoryName: String, month: YearMonth): BudgetProgress? =
            if (categoryName == DefaultCategories.FOOD.name) {
                BudgetProgress(DefaultCategories.FOOD, BigDecimal("100"), spentBefore + added.fold(BigDecimal.ZERO, BigDecimal::add))
            } else {
                null
            }
    }

    private class FakeUserPreferencesRepository : UserPreferencesRepository {
        override val themeMode: Flow<ThemeMode> = flowOf(ThemeMode.SYSTEM)
        override suspend fun setThemeMode(themeMode: ThemeMode) = Unit
        override val hideAmounts: Flow<Boolean> = flowOf(false)
        override suspend fun setHideAmounts(hide: Boolean) = Unit
        override val requireBiometrics: Flow<Boolean> = flowOf(false)
        override suspend fun setRequireBiometrics(require: Boolean) = Unit
        override val appsScriptUrl: Flow<AppsScriptUrl> = emptyFlow()
        override suspend fun setAppsScriptUrl(url: String?) = Unit
    }

    private val budgetRepository = FakeBudgetRepository(spentBefore = BigDecimal("70"))

    private val pingoDoce = PlaceSuggestion(
        place = "Pingo Doce",
        category = DefaultCategories.FOOD,
        paymentMethod = DefaultPaymentMethods.REVOLUT,
        useCount = 5,
        lastUsed = LocalDate.of(2026, 12, 1),
    )

    /** Leitor de recibo que devolve [rows] (null: foto ilegível). */
    private class FakeReceiptTextReader(var rows: List<String>? = null) : ReceiptTextReader {
        override suspend fun readRows(imageUri: String): List<String>? = rows
    }

    private val receiptReader = FakeReceiptTextReader()

    private val repository = FakeExpenseRepository()
    private val monthlyTotalRepository = FakeMonthlyTotalRepository()
    private lateinit var viewModel: AddExpenseViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val recurringExpenseRepository = FakeRecurringExpenseRepository(listOf(internet))
        val userPreferencesRepository = FakeUserPreferencesRepository()
        viewModel = AddExpenseViewModel(
            addExpense = AddExpenseUseCase(repository),
            findDuplicateExpense = FindDuplicateExpenseUseCase(repository),
            observeCategories = ObserveCategoriesUseCase(FakeCategoryRepository()),
            observePaymentMethods = ObservePaymentMethodsUseCase(FakePaymentMethodRepository()),
            observePlaceSuggestions = ObservePlaceSuggestionsUseCase(FakePlaceSuggestionRepository(listOf(pingoDoce))),
            observeRecurringPrefill = ObserveRecurringPrefillUseCase(prefillRequests),
            takeRecurringPrefill = TakeRecurringPrefillUseCase(recurringExpenseRepository, prefillRequests),
            getBudgetProgress = GetBudgetProgressUseCase(budgetRepository),
            observeHideAmounts = ObserveHideAmountsUseCase(userPreferencesRepository),
            readReceipt = ReadReceiptUseCase(receiptReader),
            observeClosedMonths = ObserveClosedMonthsUseCase(monthlyTotalRepository),
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `empty form is not valid`() {
        assertFalse(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun `area options come from the user's areas`() {
        assertEquals(DefaultCategories.all, viewModel.uiState.value.categories)
    }

    @Test
    fun `payment method options come from the user's list and the first one is selected`() {
        assertEquals(DefaultPaymentMethods.all, viewModel.uiState.value.paymentMethods)
        assertEquals(DefaultPaymentMethods.ACTIVOBANK, viewModel.uiState.value.paymentMethod)
    }

    @Test
    fun `payment method that hides reimbursement clears the reimbursement field`() {
        viewModel.onRequiresReimbursementChanged(true)
        viewModel.onPaymentMethodChanged(DefaultPaymentMethods.THIAGO)

        assertFalse(viewModel.uiState.value.showsReimbursement)
        assertFalse(viewModel.uiState.value.requiresReimbursement)
    }

    @Test
    fun `complete form is valid and saving writes to the repository`() {
        viewModel.onDateChanged(LocalDate.of(2026, 11, 3))
        viewModel.onAmountChanged("12,34")
        viewModel.onCategoryChanged(DefaultCategories.FOOD)
        viewModel.onPlaceChanged("Mercado")
        viewModel.onDescriptionChanged("Compras da semana")

        assertTrue(viewModel.uiState.value.isFormValid)

        viewModel.onSaveClicked()

        val saved = repository.added.single()
        assertEquals(BigDecimal("12.34"), saved.amount)
        assertEquals("Mercado", saved.place)
    }

    @Test
    fun `checked reimbursement requires at least 2 characters in Who`() {
        fillValidForm()
        viewModel.onRequiresReimbursementChanged(true)

        viewModel.onReimbursementPersonChanged("")
        assertFalse(viewModel.uiState.value.isFormValid)

        viewModel.onReimbursementPersonChanged(" A ")
        assertFalse(viewModel.uiState.value.isFormValid)

        viewModel.onReimbursementPersonChanged("Ana")
        assertTrue(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun `reimbursement is saved with the person and no amount to return yet`() {
        fillValidForm()
        viewModel.onRequiresReimbursementChanged(true)
        viewModel.onReimbursementPersonChanged("Ana")

        viewModel.onSaveClicked()

        val saved = repository.added.single()
        assertTrue(saved.requiresReimbursement)
        assertEquals("Ana", saved.reimbursementPerson)
        assertEquals(null, saved.reimbursementAmount)
    }

    @Test
    fun `unchecked reimbursement or Thiago payment method do not require Who`() {
        fillValidForm()
        viewModel.onReimbursementPersonChanged("")

        assertTrue(viewModel.uiState.value.isFormValid)

        viewModel.onRequiresReimbursementChanged(true)
        viewModel.onPaymentMethodChanged(DefaultPaymentMethods.THIAGO)
        assertTrue(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun `after saving the form is cleared but keeps date and payment method`() {
        viewModel.onDateChanged(LocalDate.of(2026, 11, 3))
        viewModel.onPaymentMethodChanged(DefaultPaymentMethods.REVOLUT)
        fillValidForm()

        viewModel.onSaveClicked()

        val state = viewModel.uiState.value
        assertEquals(LocalDate.of(2026, 11, 3), state.date)
        assertEquals(DefaultPaymentMethods.REVOLUT, state.paymentMethod)
        assertEquals("", state.amountText)
        assertEquals(null, state.category)
        assertEquals("", state.place)
        assertEquals("", state.description)
    }

    @Test
    fun `typing the place shows the matching suggestions`() {
        assertTrue(viewModel.uiState.value.matchingPlaceSuggestions.isEmpty())

        viewModel.onPlaceChanged("pin")

        assertEquals(listOf(pingoDoce), viewModel.uiState.value.matchingPlaceSuggestions)
    }

    @Test
    fun `choosing a suggestion fills place, area and payment method and hides the list`() {
        viewModel.onCategoryChanged(DefaultCategories.LEISURE)
        viewModel.onPlaceChanged("pin")

        viewModel.onPlaceSuggestionSelected(pingoDoce)

        val state = viewModel.uiState.value
        assertEquals("Pingo Doce", state.place)
        assertEquals(DefaultCategories.FOOD, state.category)
        assertEquals(DefaultPaymentMethods.REVOLUT, state.paymentMethod)
        assertTrue(state.matchingPlaceSuggestions.isEmpty())
    }

    @Test
    fun `suggestion without area or payment method keeps the current ones`() {
        viewModel.onCategoryChanged(DefaultCategories.LEISURE)
        viewModel.onPaymentMethodChanged(DefaultPaymentMethods.COVERFLEX)

        viewModel.onPlaceSuggestionSelected(pingoDoce.copy(category = null, paymentMethod = null))

        assertEquals(DefaultCategories.LEISURE, viewModel.uiState.value.category)
        assertEquals(DefaultPaymentMethods.COVERFLEX, viewModel.uiState.value.paymentMethod)
    }

    @Test
    fun `suggestion with a payment method that hides reimbursement clears the reimbursement field`() {
        viewModel.onRequiresReimbursementChanged(true)

        viewModel.onPlaceSuggestionSelected(pingoDoce.copy(paymentMethod = DefaultPaymentMethods.THIAGO))

        assertFalse(viewModel.uiState.value.requiresReimbursement)
    }

    @Test
    fun `reminder of a recurring expense fills the form and is consumed`() {
        prefillRequests.request(internet.id)

        val state = viewModel.uiState.value
        assertEquals(YearMonth.now().atDay(8), state.date)
        assertEquals("35,99", state.amountText)
        assertEquals(DefaultPaymentMethods.REVOLUT, state.paymentMethod)
        assertEquals(DefaultCategories.COMMUNICATION, state.category)
        assertEquals("MEO", state.place)
        assertEquals("Internet", state.description)
        assertEquals(null, prefillRequests.pending.value)
    }

    @Test
    fun `saving an expense that takes the area to 80 percent of the budget warns`() = runTest {
        // € 70 já gastos + € 12,34 = 82% de € 100.
        budgetRepository.added += BigDecimal("12.34")
        fillValidForm()

        viewModel.onSaveClicked()

        val event = viewModel.events.first() as AddExpenseEvent.Saved
        assertEquals(
            "Despesa salva. Alimentação: 82% do orçamento do mês (€ 82,34 de € 100,00).",
            event.budgetWarning?.resolveForTest(),
        )
    }

    @Test
    fun `saving in an area below 80 percent or without budget does not warn`() = runTest {
        viewModel.onAmountChanged("5,00")
        viewModel.onCategoryChanged(DefaultCategories.LEISURE)
        viewModel.onPlaceChanged("Cinema")
        viewModel.onDescriptionChanged("Filme")

        viewModel.onSaveClicked()

        assertEquals(null, (viewModel.events.first() as AddExpenseEvent.Saved).budgetWarning)
    }

    @Test
    fun `a date in a closed month cannot be saved`() {
        fillValidForm()
        assertTrue(viewModel.uiState.value.isFormValid)

        monthlyTotalRepository.closedMonths.value = setOf(YearMonth.from(viewModel.uiState.value.date))

        assertFalse(viewModel.uiState.value.isFormValid)
        assertEquals(
            "Mês encerrado: escolha uma data de outro mês.",
            viewModel.uiState.value.dateError?.resolveForTest(),
        )
    }

    private fun fillValidForm() {
        viewModel.onAmountChanged("12,34")
        viewModel.onCategoryChanged(DefaultCategories.FOOD)
        viewModel.onPlaceChanged("Mercado")
        viewModel.onDescriptionChanged("Compras da semana")
    }

    @Test
    fun `saving the same expense again asks before saving`() {
        fillValidForm()
        viewModel.onSaveClicked()
        // Mesmo valor, Local (outra grafia) e data.
        viewModel.onAmountChanged("12,34")
        viewModel.onCategoryChanged(DefaultCategories.FOOD)
        viewModel.onPlaceChanged(" mercado ")
        viewModel.onDescriptionChanged("Outra descrição")

        viewModel.onSaveClicked()

        val warning = viewModel.uiState.value.duplicateWarning
        assertEquals(
            "Parece repetido: já existe um gasto de € 12,34 em \"mercado\" hoje. Salvar mesmo assim?",
            warning?.resolveForTest(),
        )
        assertEquals(1, repository.added.size)
        assertEquals("12,34", viewModel.uiState.value.amountText)

        viewModel.onDuplicateConfirmed()

        assertEquals(2, repository.added.size)
        assertEquals(null, viewModel.uiState.value.duplicateWarning)
    }

    @Test
    fun `cancelling the duplicate warning keeps the form`() {
        fillValidForm()
        viewModel.onSaveClicked()
        fillValidForm()
        viewModel.onSaveClicked()

        viewModel.onDuplicateDismissed()

        assertEquals(null, viewModel.uiState.value.duplicateWarning)
        assertEquals(1, repository.added.size)
        assertEquals("Mercado", viewModel.uiState.value.place)
    }

    @Test
    fun `different amount, place or date is not a duplicate`() {
        val saved = Expense(
            date = LocalDate.of(2026, 12, 5),
            amount = BigDecimal("12.50"),
            paymentMethod = DefaultPaymentMethods.ACTIVOBANK,
            category = DefaultCategories.FOOD,
            place = "Pingo Doce",
            description = "Compras",
            requiresReimbursement = false,
            reimbursementPerson = null,
        )
        val list = listOf(saved)

        assertEquals(saved, list.findDuplicateOf(saved.copy(amount = BigDecimal("12.5"), place = "pingo doce")))
        assertEquals(null, list.findDuplicateOf(saved.copy(amount = BigDecimal("12.51"))))
        assertEquals(null, list.findDuplicateOf(saved.copy(place = "Continente")))
        assertEquals(null, list.findDuplicateOf(saved.copy(date = LocalDate.of(2026, 12, 6))))
    }

    @Test
    fun `receipt fills amount, date and place and keeps the rest`() = runTest {
        val yesterday = LocalDate.now().minusDays(1)
        receiptReader.rows = listOf(
            "Pingo Doce",
            "Data ${yesterday.format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"))}",
            "TOTAL A PAGAR 12,50 €",
        )
        viewModel.onDescriptionChanged("Compras")

        viewModel.onReceiptImagePicked("content://receipt")

        val state = viewModel.uiState.value
        assertEquals("12,50", state.amountText)
        assertEquals(yesterday, state.date)
        assertEquals("Pingo Doce", state.place)
        assertEquals("Compras", state.description)
        assertFalse(state.isReadingReceipt)
        val event = viewModel.events.first() as AddExpenseEvent.ReceiptRead
        assertTrue(event.message.resolveForTest().startsWith("Lido do recibo: € 12,50"))
    }

    @Test
    fun `unreadable receipt changes nothing and says why`() = runTest {
        receiptReader.rows = null
        viewModel.onAmountChanged("3,00")

        viewModel.onReceiptImagePicked("content://receipt")

        assertEquals("3,00", viewModel.uiState.value.amountText)
        val event = viewModel.events.first() as AddExpenseEvent.ReceiptRead
        assertEquals("Não foi possível ler a foto. Tente de novo.", event.message.resolveForTest())
    }
}
