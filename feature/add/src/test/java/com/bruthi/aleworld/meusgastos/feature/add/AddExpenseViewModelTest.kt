package com.bruthi.aleworld.meusgastos.feature.add

import com.bruthi.aleworld.meusgastos.core.data.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.SettleReimbursementResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class AddExpenseViewModelTest {

    private class FakeExpenseRepository : ExpenseRepository {
        val added = mutableListOf<Expense>()
        override suspend fun addExpense(expense: Expense) {
            added += expense
        }

        override fun requestSync(month: YearMonth) = Unit

        override fun observeExpenses(month: YearMonth): Flow<List<Expense>> = flowOf(emptyList())

        override val isSyncing: Flow<Boolean> = flowOf(false)

        override suspend fun settleReimbursement(
            expenseId: Long,
            amount: BigDecimal,
            paymentMethod: PaymentMethod,
        ): SettleReimbursementResult = SettleReimbursementResult.Success

        override fun observeMonthsWithExpenses(): Flow<List<YearMonth>> = flowOf(emptyList())
    }

    private val repository = FakeExpenseRepository()
    private lateinit var viewModel: AddExpenseViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = AddExpenseViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `formulário vazio não é válido`() {
        assertFalse(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun `formulário completo é válido e salvar grava no repositório`() {
        viewModel.onDateChanged(LocalDate.of(2026, 11, 3))
        viewModel.onAmountChanged("12,34")
        viewModel.onCategoryChanged(ExpenseCategory.ALIMENTACAO)
        viewModel.onPlaceChanged("Mercado")
        viewModel.onDescriptionChanged("Compras da semana")

        assertTrue(viewModel.uiState.value.isFormValid)

        viewModel.onSaveClicked()

        val saved = repository.added.single()
        assertEquals(BigDecimal("12.34"), saved.amount)
        assertEquals("Mercado", saved.place)
    }

    @Test
    fun `ressarcimento marcado exige pelo menos 2 caracteres em Quem`() {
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
    fun `ressarcimento desmarcado ou forma Thiago nao exigem Quem`() {
        fillValidForm()
        viewModel.onReimbursementPersonChanged("")

        assertTrue(viewModel.uiState.value.isFormValid)

        viewModel.onRequiresReimbursementChanged(true)
        viewModel.onPaymentMethodChanged(PaymentMethod.THIAGO)
        assertTrue(viewModel.uiState.value.isFormValid)
    }

    private fun fillValidForm() {
        viewModel.onAmountChanged("12,34")
        viewModel.onCategoryChanged(ExpenseCategory.ALIMENTACAO)
        viewModel.onPlaceChanged("Mercado")
        viewModel.onDescriptionChanged("Compras da semana")
    }
}
