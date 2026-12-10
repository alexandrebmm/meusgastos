package com.bruthi.aleworld.meusgastos.feature.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.color.colors
import com.bruthi.aleworld.meusgastos.core.ui.component.CurrencyTextField
import com.bruthi.aleworld.meusgastos.core.ui.component.DatePickerField
import com.bruthi.aleworld.meusgastos.core.ui.component.LabeledDropdown
import com.bruthi.aleworld.meusgastos.core.ui.component.LabeledRadioGroup
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.dataprovider.AddExpenseUiStatePreviewParameterProvider
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate

private val AmountFontSize = 24.sp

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

    AddExpenseContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onDateChanged = viewModel::onDateChanged,
        onAmountChanged = viewModel::onAmountChanged,
        onPaymentMethodChanged = viewModel::onPaymentMethodChanged,
        onRequiresReimbursementChanged = viewModel::onRequiresReimbursementChanged,
        onReimbursementPersonChanged = viewModel::onReimbursementPersonChanged,
        onCategoryChanged = viewModel::onCategoryChanged,
        onPlaceChanged = viewModel::onPlaceChanged,
        onDescriptionChanged = viewModel::onDescriptionChanged,
        onSaveClicked = viewModel::onSaveClicked,
    )
}

/**
 * Conteúdo da tela, sem ViewModel: recebe o estado e devolve as ações por callbacks.
 * Separado da [AddExpenseScreen] para poder ser exibido nos previews.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun AddExpenseContent(
    uiState: AddExpenseUiState,
    snackbarHostState: SnackbarHostState,
    onDateChanged: (LocalDate) -> Unit,
    onAmountChanged: (String) -> Unit,
    onPaymentMethodChanged: (PaymentMethod) -> Unit,
    onRequiresReimbursementChanged: (Boolean) -> Unit,
    onReimbursementPersonChanged: (String) -> Unit,
    onCategoryChanged: (ExpenseCategory) -> Unit,
    onPlaceChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onSaveClicked: () -> Unit,
) {
    // Encadeamento do teclado: Valor -> (abre) Área -> Local -> Descrição -> fecha o teclado.
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val placeFocusRequester = remember { FocusRequester() }
    val descriptionFocusRequester = remember { FocusRequester() }
    var isCategoryMenuExpanded by rememberSaveable { mutableStateOf(false) }
    // Pedido para focar o "Local" assim que o menu da Área fechar após uma escolha.
    var focusPlaceRequested by remember { mutableStateOf(false) }
    // O item de ressarcimento some com a forma Thiago e desloca as posições seguintes.
    val showsReimbursement = uiState.showsReimbursement
    val itemIndexOf = { baseIndex: Int -> if (showsReimbursement) baseIndex + 1 else baseIndex }

    LaunchedEffect(focusPlaceRequested) {
        if (focusPlaceRequested) {
            listState.bringItemIntoView(itemIndexOf(ITEM_INDEX_PLACE))
            placeFocusRequester.requestFocus()
            keyboardController?.show()
            focusPlaceRequested = false
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Nova despesa") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        // LazyColumn: cada campo é um item, e a tela rola quando o conteúdo não cabe
        // (ex.: teclado aberto ou telas pequenas). O estado dos campos fica no ViewModel,
        // então nada se perde quando um item sai da área visível.
        //
        // Com o app desenhando de ponta a ponta (edge-to-edge), o teclado não encolhe a
        // janela: o imePadding encolhe a lista para acima do teclado, e assim dá para rolar
        // até o fim (botão Salvar). O consumeWindowInsets evita somar de novo o espaço que
        // a barra superior e a barra de navegação do app já ocupam.
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "data") {
                DatePickerField(
                    label = "Data",
                    date = uiState.date,
                    onDateSelected = onDateChanged,
                )
            }

            item(key = "valor") {
                CurrencyTextField(
                    label = "Valor",
                    value = uiState.amountText,
                    onValueChange = onAmountChanged,
                    isError = uiState.amountError != null,
                    supportingText = uiState.amountError,
                    // Vazio, o campo fica em branco (sem o "0,00").
                    showEmptyMask = false,
                    imeAction = ImeAction.Next,
                    onImeAction = {
                        // Fecha o teclado e abre o menu da Área.
                        focusManager.clearFocus()
                        scope.launch {
                            listState.bringItemIntoView(itemIndexOf(ITEM_INDEX_CATEGORY))
                            isCategoryMenuExpanded = true
                        }
                    },
                )
            }

            item(key = "forma") {
                // O grupo assume as cores da forma escolhida (as mesmas da planilha).
                val paymentMethodColors = uiState.paymentMethod?.colors()
                LabeledRadioGroup(
                    label = "Forma",
                    options = uiState.paymentMethods,
                    selected = uiState.paymentMethod,
                    optionLabel = PaymentMethod::label,
                    onSelected = onPaymentMethodChanged,
                    isError = uiState.paymentMethodError != null,
                    supportingText = uiState.paymentMethodError,
                    containerColor = paymentMethodColors?.container ?: Color.Unspecified,
                    contentColor = paymentMethodColors?.content ?: Color.Unspecified,
                )
            }

            if (showsReimbursement) {
                item(key = "ressarcimento") {
                    ReimbursementField(
                        requiresReimbursement = uiState.requiresReimbursement,
                        onRequiresReimbursementChanged = onRequiresReimbursementChanged,
                        person = uiState.reimbursementPerson,
                        onPersonChanged = onReimbursementPersonChanged,
                    )
                }
            }

            item(key = "area") {
                // Depois de escolhida, o campo assume as cores da área (as mesmas da planilha).
                val categoryColors = uiState.category?.colors()
                LabeledDropdown(
                    label = "Área",
                    options = uiState.categories,
                    selected = uiState.category,
                    optionLabel = ExpenseCategory::label,
                    onSelected = { category ->
                        onCategoryChanged(category)
                        focusPlaceRequested = true
                    },
                    expanded = isCategoryMenuExpanded,
                    onExpandedChange = { isCategoryMenuExpanded = it },
                    isError = uiState.categoryError != null,
                    supportingText = uiState.categoryError,
                    containerColor = categoryColors?.container ?: Color.Unspecified,
                    contentColor = categoryColors?.content ?: Color.Unspecified,
                )
            }

            item(key = "local") {
                OutlinedTextField(
                    value = uiState.place,
                    onValueChange = onPlaceChanged,
                    label = { Text("Local") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            scope.launch {
                                listState.bringItemIntoView(itemIndexOf(ITEM_INDEX_DESCRIPTION))
                                descriptionFocusRequester.requestFocus()
                            }
                        },
                    ),
                    textStyle = LocalTextStyle.current.copy(fontSize = AmountFontSize),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(placeFocusRequester),
                )
            }

            item(key = "descricao") {
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = onDescriptionChanged,
                    label = { Text("Descrição") },
                    minLines = 2,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    // O botão de ação aqui apenas fecha o teclado.
                    keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                    textStyle = LocalTextStyle.current.copy(fontSize = AmountFontSize),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(descriptionFocusRequester),
                )
            }

            item(key = "salvar") {
                Button(
                    onClick = onSaveClicked,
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
}

// Posição de cada campo na LazyColumn (na mesma ordem dos itens acima), sem contar o item
// de ressarcimento; quando ele aparece, itemIndexOf soma 1 às posições abaixo dele.
private const val ITEM_INDEX_CATEGORY = 3
private const val ITEM_INDEX_PLACE = 4
private const val ITEM_INDEX_DESCRIPTION = 5

/**
 * Um item da LazyColumn só existe (e só pode receber foco) quando está composto,
 * ou seja, visível. Se não estiver, rola até ele antes de focar.
 */
private suspend fun LazyListState.bringItemIntoView(index: Int) {
    if (layoutInfo.visibleItemsInfo.none { it.index == index }) {
        animateScrollToItem(index)
    }
}

// region Preview

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun AddExpenseContentPreview(
    @PreviewParameter(AddExpenseUiStatePreviewParameterProvider::class) uiState: AddExpenseUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        AddExpenseContent(
            uiState = uiState,
            snackbarHostState = remember { SnackbarHostState() },
            onDateChanged = {},
            onAmountChanged = {},
            onPaymentMethodChanged = {},
            onRequiresReimbursementChanged = {},
            onReimbursementPersonChanged = {},
            onCategoryChanged = {},
            onPlaceChanged = {},
            onDescriptionChanged = {},
            onSaveClicked = {},
        )
    }
}

// endregion
