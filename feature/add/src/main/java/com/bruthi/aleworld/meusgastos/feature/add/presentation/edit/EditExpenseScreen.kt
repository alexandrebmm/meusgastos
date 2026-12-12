package com.bruthi.aleworld.meusgastos.feature.add.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import com.bruthi.aleworld.meusgastos.feature.add.presentation.add.AddExpenseContent
import com.bruthi.aleworld.meusgastos.feature.add.presentation.edit.dataprovider.EditExpenseUiStatePreviewParameterProvider
import java.time.LocalDate
import kotlinx.coroutines.flow.collectLatest

/**
 * Tela "Editar despesa", aberta pelo botão "Editar" dos detalhes do gasto (Listar). Usa o
 * mesmo formulário da tela de adicionar; "Salvar alterações" grava e volta ([onBack]).
 *
 * O gasto é carregado uma vez por abertura da tela: a marca fica num rememberSaveable,
 * para girar o celular não desfazer o que já foi alterado.
 */
@Composable
fun EditExpenseScreen(
    expenseId: Long,
    onBack: () -> Unit,
    viewModel: EditExpenseViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var started by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(expenseId) {
        if (!started) {
            viewModel.start(expenseId)
            started = true
        }
    }
    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                EditExpenseEvent.Saved -> onBack()
            }
        }
    }

    EditExpenseContent(
        uiState = uiState,
        onBack = onBack,
        onDateChanged = viewModel::onDateChanged,
        onAmountChanged = viewModel::onAmountChanged,
        onPaymentMethodChanged = viewModel::onPaymentMethodChanged,
        onCategoryChanged = viewModel::onCategoryChanged,
        onPlaceChanged = viewModel::onPlaceChanged,
        onPlaceSuggestionSelected = viewModel::onPlaceSuggestionSelected,
        onDescriptionChanged = viewModel::onDescriptionChanged,
        onSaveClicked = viewModel::onSaveClicked,
        onMessageShown = viewModel::onMessageShown,
    )
}

/**
 * Conteúdo sem ViewModel: o formulário (o mesmo de adicionar, no modo de edição), ou o
 * progresso enquanto carrega, ou o aviso de gasto não encontrado. Erros ao gravar
 * aparecem numa snackbar.
 */
@Composable
internal fun EditExpenseContent(
    uiState: EditExpenseUiState,
    onBack: () -> Unit,
    onDateChanged: (LocalDate) -> Unit,
    onAmountChanged: (String) -> Unit,
    onPaymentMethodChanged: (PaymentMethod) -> Unit,
    onCategoryChanged: (ExpenseCategory) -> Unit,
    onPlaceChanged: (String) -> Unit,
    onPlaceSuggestionSelected: (PlaceSuggestion) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onSaveClicked: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it.asString(context))
            onMessageShown()
        }
    }

    when {
        uiState.isLoading -> Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier.fillMaxSize(),
        ) {
            CircularProgressIndicator()
        }
        uiState.notFound -> Column(
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
        ) {
            Text(
                text = stringResource(R.string.edit_not_found),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onBack) { Text(stringResource(R.string.action_back)) }
        }
        else -> AddExpenseContent(
            uiState = uiState.form,
            snackbarHostState = snackbarHostState,
            onDateChanged = onDateChanged,
            onAmountChanged = onAmountChanged,
            onPaymentMethodChanged = onPaymentMethodChanged,
            onRequiresReimbursementChanged = {},
            onReimbursementPersonChanged = {},
            onCategoryChanged = onCategoryChanged,
            onPlaceChanged = onPlaceChanged,
            onPlaceSuggestionSelected = onPlaceSuggestionSelected,
            onDescriptionChanged = onDescriptionChanged,
            onSaveClicked = onSaveClicked,
            title = stringResource(R.string.edit_title),
            saveLabel = stringResource(R.string.edit_save),
            onBack = onBack,
            autoFocusAmount = false,
            allowedMonth = uiState.month,
            showsReimbursementField = false,
        )
    }
}

// region Preview

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun EditExpenseContentPreview(
    @PreviewParameter(EditExpenseUiStatePreviewParameterProvider::class) uiState: EditExpenseUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        EditExpenseContent(
            uiState = uiState,
            onBack = {},
            onDateChanged = {},
            onAmountChanged = {},
            onPaymentMethodChanged = {},
            onCategoryChanged = {},
            onPlaceChanged = {},
            onPlaceSuggestionSelected = {},
            onDescriptionChanged = {},
            onSaveClicked = {},
            onMessageShown = {},
        )
    }
}

// endregion
