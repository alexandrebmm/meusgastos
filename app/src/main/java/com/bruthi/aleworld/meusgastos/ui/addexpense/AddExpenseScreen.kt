package com.bruthi.aleworld.meusgastos.ui.addexpense

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.domain.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.domain.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.ui.addexpense.components.CurrencyTextField
import com.bruthi.aleworld.meusgastos.ui.addexpense.components.DatePickerField
import com.bruthi.aleworld.meusgastos.ui.addexpense.components.LabeledDropdown
import com.bruthi.aleworld.meusgastos.ui.addexpense.components.LabeledRadioGroup
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    viewModel: AddExpenseViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                AddExpenseEvent.Saved -> snackbarHostState.showSnackbar("Despesa salva!")
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Nova despesa") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DatePickerField(
                label = "Data",
                date = uiState.date,
                onDateSelected = viewModel::onDateChanged,
            )

            CurrencyTextField(
                label = "Valor",
                value = uiState.amountText,
                onValueChange = viewModel::onAmountChanged,
                isError = uiState.amountError != null,
                supportingText = uiState.amountError,
            )

            LabeledRadioGroup(
                label = "Forma",
                options = PaymentMethod.entries,
                selected = uiState.paymentMethod,
                optionLabel = PaymentMethod::label,
                onSelected = viewModel::onPaymentMethodChanged,
                isError = uiState.paymentMethodError != null,
                supportingText = uiState.paymentMethodError,
            )

            LabeledDropdown(
                label = "Área",
                options = ExpenseCategory.entries,
                selected = uiState.category,
                optionLabel = ExpenseCategory::label,
                onSelected = viewModel::onCategoryChanged,
                isError = uiState.categoryError != null,
                supportingText = uiState.categoryError,
            )

            OutlinedTextField(
                value = uiState.place,
                onValueChange = viewModel::onPlaceChanged,
                label = { Text("Local") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = uiState.description,
                onValueChange = viewModel::onDescriptionChanged,
                label = { Text("Descrição") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = viewModel::onSaveClicked,
                enabled = uiState.isFormValid && !uiState.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp), strokeWidth = 2.dp)
                }
                Text("Salvar")
            }
        }
    }
}
