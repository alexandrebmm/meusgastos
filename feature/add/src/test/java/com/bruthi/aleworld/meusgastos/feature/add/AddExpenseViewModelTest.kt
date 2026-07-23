package com.bruthi.aleworld.meusgastos.feature.add

import com.bruthi.aleworld.meusgastos.domain.model.Expense
import com.bruthi.aleworld.meusgastos.domain.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.domain.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.domain.repository.ExpenseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Demonstra o padrão de teste habilitado pela clean architecture: o
 * ViewModel é testado isoladamente com um fake do [ExpenseRepository], sem
 * precisar de Room, Retrofit ou Android.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AddExpenseViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeExpenseRepository
    private lateinit var viewModel: AddExpenseViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeExpenseRepository()
        viewModel = AddExpenseViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `forma de pagamento comeca com ActivoBank selecionado por padrao`() {
        assertEquals(PaymentMethod.ACTIVOBANK, viewModel.uiState.value.paymentMethod)
    }

    @Test
    fun `isSaveEnabled so fica verdadeiro quando valor, area, local e descricao estao preenchidos`() {
        assertFalse(viewModel.uiState.value.isSaveEnabled)

        viewModel.onAmountChanged("12,50")
        assertFalse(viewModel.uiState.value.isSaveEnabled)

        viewModel.onCategoryChanged(ExpenseCategory.ALIMENTACAO)
        assertFalse(viewModel.uiState.value.isSaveEnabled)

        viewModel.onPlaceChanged("Mercado")
        assertFalse(viewModel.uiState.value.isSaveEnabled)

        viewModel.onDescriptionChanged("Compras da semana")
        assertTrue(viewModel.uiState.value.isSaveEnabled)
    }

    @Test
    fun `salvar com campos obrigatorios incompletos nao persiste nada`() = runTest(dispatcher) {
        viewModel.onAmountChanged("12,50")

        viewModel.onSaveClicked()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(repository.savedExpenses.isEmpty())
    }

    @Test
    fun `salvar com dados validos persiste a despesa e reseta o formulario`() = runTest(dispatcher) {
        viewModel.onAmountChanged("12,50")
        viewModel.onPaymentMethodChanged(PaymentMethod.DINHEIRO)
        viewModel.onCategoryChanged(ExpenseCategory.ALIMENTACAO)
        viewModel.onPlaceChanged("Mercado")
        viewModel.onDescriptionChanged("Compras da semana")

        viewModel.onSaveClicked()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, repository.savedExpenses.size)
        val saved = repository.savedExpenses.first()
        assertEquals(PaymentMethod.DINHEIRO, saved.paymentMethod)
        assertEquals(ExpenseCategory.ALIMENTACAO, saved.category)
        assertEquals("Mercado", saved.place)

        val state = viewModel.uiState.value
        assertEquals("", state.amountText)
        assertEquals(PaymentMethod.ACTIVOBANK, state.paymentMethod)
    }
}

private class FakeExpenseRepository : ExpenseRepository {
    val savedExpenses = mutableListOf<Expense>()

    override suspend fun addExpense(expense: Expense) {
        savedExpenses.add(expense)
    }
}
