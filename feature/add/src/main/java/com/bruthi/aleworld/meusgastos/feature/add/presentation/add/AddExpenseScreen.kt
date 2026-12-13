package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.color.colors
import com.bruthi.aleworld.meusgastos.core.ui.component.CurrencyTextField
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import com.bruthi.aleworld.meusgastos.feature.add.presentation.add.dataprovider.AddExpenseUiStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.ColoredChipGroup
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.DateShortcuts
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.PlaceSuggestionList
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.ReimbursementField
import com.bruthi.aleworld.meusgastos.feature.add.presentation.edit.EditExpenseScreen
import com.bruthi.aleworld.meusgastos.feature.add.presentation.receipt.ReceiptScanAction
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AddExpenseScreen(
    viewModel: AddExpenseViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val amountFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is AddExpenseEvent.Saved -> {
                    // Pronto para o próximo gasto: o cursor volta para o Valor.
                    amountFocusRequester.requestFocus()
                    keyboardController?.show()
                    val warning = event.budgetWarning
                    if (warning != null) {
                        // Aviso de orçamento: fica mais tempo na tela.
                        snackbarHostState.showSnackbar(warning.asString(context), duration = SnackbarDuration.Long)
                    } else {
                        snackbarHostState.showSnackbar(context.getString(R.string.add_saved))
                    }
                }
                is AddExpenseEvent.ReceiptRead ->
                    snackbarHostState.showSnackbar(event.message.asString(context), duration = SnackbarDuration.Long)
            }
        }
    }

    AddExpenseContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        amountFocusRequester = amountFocusRequester,
        onDateChanged = viewModel::onDateChanged,
        onAmountChanged = viewModel::onAmountChanged,
        onPaymentMethodChanged = viewModel::onPaymentMethodChanged,
        onRequiresReimbursementChanged = viewModel::onRequiresReimbursementChanged,
        onReimbursementPersonChanged = viewModel::onReimbursementPersonChanged,
        onReimbursementAmountChanged = viewModel::onReimbursementAmountChanged,
        onDuplicateConfirmed = viewModel::onDuplicateConfirmed,
        onDuplicateDismissed = viewModel::onDuplicateDismissed,
        onCategoryChanged = viewModel::onCategoryChanged,
        onPlaceChanged = viewModel::onPlaceChanged,
        onPlaceSuggestionSelected = viewModel::onPlaceSuggestionSelected,
        onDescriptionChanged = viewModel::onDescriptionChanged,
        onSaveClicked = viewModel::onSaveClicked,
        topBarActions = {
            ReceiptScanAction(
                isReading = uiState.isReadingReceipt,
                onImagePicked = viewModel::onReceiptImagePicked,
            )
        },
    )
}

/**
 * Conteúdo da tela, sem ViewModel: recebe o estado e devolve as ações por callbacks.
 * Separado da [AddExpenseScreen] para poder ser exibido nos previews.
 *
 * Feita para preencher rápido, quase sem digitar:
 * - o Valor já abre com o cursor e o teclado numérico (se estiver vazio);
 * - a Data é "Hoje" e muda em um toque ("Ontem" ou o calendário);
 * - Forma e Área aparecem como etiquetas coloridas: um toque escolhe, sem abrir menu. A
 *   Área começa só com as 5 mais usadas ([DEFAULT_VISIBLE_CATEGORY_NAMES]) e "Ver mais"
 *   mostra as outras. Escolher a Área já leva o cursor para o Local;
 * - ao digitar o Local, aparecem os Locais já usados ([PlaceSuggestionList]); escolher um
 *   preenche também a Área e a Forma que costumam ir com ele e leva o cursor para a
 *   Descrição;
 * - "Próximo" no teclado passa de Valor para as etiquetas (fecha o teclado), de Local para
 *   Descrição, e "Concluir" na Descrição já salva quando tudo está preenchido;
 * - o botão "Salvar" fica fixo embaixo, sempre visível (acima do teclado).
 *
 * - "Ler recibo" ([topBarActions], só em "Adicionar"): a foto do recibo preenche Valor,
 *   Data e Local.
 *
 * A mesma tela serve para editar um gasto ([EditExpenseScreen]): [title], [saveLabel] e o
 * botão de voltar ([onBack]) mudam, o Valor não abre sozinho ([autoFocusAmount]), a Data
 * fica presa ao mês do gasto ([allowedMonth]) e não há "Requer ressarcimento?"
 * ([showsReimbursementField]).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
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
    onPlaceSuggestionSelected: (PlaceSuggestion) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onSaveClicked: () -> Unit,
    amountFocusRequester: FocusRequester = remember { FocusRequester() },
    today: LocalDate = LocalDate.now(),
    title: String = stringResource(R.string.add_title),
    saveLabel: String = stringResource(R.string.action_save),
    onBack: (() -> Unit)? = null,
    autoFocusAmount: Boolean = true,
    allowedMonth: YearMonth? = null,
    showsReimbursementField: Boolean = true,
    onReimbursementAmountChanged: (String) -> Unit = {},
    onDuplicateConfirmed: () -> Unit = {},
    onDuplicateDismissed: () -> Unit = {},
    topBarActions: @Composable RowScope.() -> Unit = {},
) {
    uiState.duplicateWarning?.let { message ->
        DuplicateExpenseDialog(
            message = message.asString(),
            onConfirm = onDuplicateConfirmed,
            onDismiss = onDuplicateDismissed,
        )
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val placeFocusRequester = remember { FocusRequester() }
    val descriptionFocusRequester = remember { FocusRequester() }
    // Área: começa só com as 5 mais usadas; "Ver mais" mostra as outras.
    var showAllCategories by rememberSaveable { mutableStateOf(false) }
    var showAllPaymentMethods by rememberSaveable { mutableStateOf(false) }
    // As sugestões de Local só aparecem com o campo Local em foco.
    var isPlaceFocused by remember { mutableStateOf(false) }
    // Rola a tela para o Local e as sugestões ficarem acima do teclado e do "Salvar".
    val placeBringIntoViewRequester = remember { BringIntoViewRequester() }
    val placeSuggestions = uiState.matchingPlaceSuggestions
    val showsPlaceSuggestions = isPlaceFocused && placeSuggestions.isNotEmpty()
    LaunchedEffect(showsPlaceSuggestions, placeSuggestions.size) {
        if (showsPlaceSuggestions) {
            // Espera um quadro para a lista já estar medida antes de rolar até ela.
            withFrameNanos { }
            placeBringIntoViewRequester.bringIntoView()
        }
    }

    // Ao abrir a tela com o Valor vazio, já começa por ele.
    LaunchedEffect(Unit) {
        if (autoFocusAmount && uiState.amountText.isEmpty()) {
            amountFocusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    onBack?.let {
                        IconButton(onClick = it) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                        }
                    }
                },
                actions = topBarActions,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            SaveBar(
                label = saveLabel,
                enabled = uiState.isFormValid && !uiState.isSaving,
                isSaving = uiState.isSaving,
                onClick = onSaveClicked,
            )
        },
    ) { paddingValues ->
        // A barra do "Salvar" sobe com o teclado (imePadding nela), e o Scaffold já tira a
        // altura dela daqui; por isso o conteúdo só precisa rolar. Ao focar um campo, a
        // rolagem o traz para a área visível sozinha.
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            DateShortcuts(
                date = uiState.date,
                onDateSelected = onDateChanged,
                today = today,
                allowedMonth = allowedMonth,
            )

            CurrencyTextField(
                label = stringResource(R.string.label_amount),
                value = uiState.amountText,
                onValueChange = onAmountChanged,
                isError = uiState.amountError != null,
                supportingText = uiState.amountError?.asString(),
                // Vazio, o campo fica em branco (sem o "0,00").
                showEmptyMask = false,
                imeAction = ImeAction.Next,
                // Fecha o teclado para mostrar as etiquetas de Forma e Área.
                onImeAction = { focusManager.clearFocus() },
                modifier = Modifier.focusRequester(amountFocusRequester),
            )

            ColoredChipGroup(
                label = stringResource(R.string.label_payment_method),
                options = uiState.paymentMethods,
                collapsedOptions = uiState.shortcutPaymentMethods,
                expanded = showAllPaymentMethods,
                onExpandedChange = { showAllPaymentMethods = it },
                selected = uiState.paymentMethod,
                optionLabel = PaymentMethod::label,
                optionColors = { it.colors() },
                onSelected = { paymentMethod ->
                    onPaymentMethodChanged(paymentMethod)
                    // Escolhida a Forma, a lista volta a ficar recolhida (a escolhida
                    // continua visível mesmo se não for uma das 3 primeiras).
                    showAllPaymentMethods = false
                },
                errorText = uiState.paymentMethodError?.asString(),
            )

            if (showsReimbursementField && uiState.showsReimbursement) {
                ReimbursementField(
                    requiresReimbursement = uiState.requiresReimbursement,
                    onRequiresReimbursementChanged = onRequiresReimbursementChanged,
                    person = uiState.reimbursementPerson,
                    onPersonChanged = onReimbursementPersonChanged,
                    amountText = uiState.reimbursementAmountText,
                    onAmountChanged = onReimbursementAmountChanged,
                    expenseAmount = uiState.amount,
                    amountError = uiState.reimbursementAmountError?.asString(),
                )
            }

            ColoredChipGroup(
                label = stringResource(R.string.label_category),
                options = uiState.orderedCategories,
                collapsedOptions = uiState.shortcutCategories,
                expanded = showAllCategories,
                onExpandedChange = { showAllCategories = it },
                selected = uiState.category,
                optionLabel = ExpenseCategory::label,
                optionColors = { it.colors() },
                onSelected = { category ->
                    onCategoryChanged(category)
                    // Com o Local ainda vazio, segue direto para ele.
                    if (uiState.place.isBlank()) {
                        placeFocusRequester.requestFocus()
                        keyboardController?.show()
                    }
                },
                errorText = uiState.categoryError?.asString(),
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.bringIntoViewRequester(placeBringIntoViewRequester),
            ) {
                OutlinedTextField(
                    value = uiState.place,
                    onValueChange = onPlaceChanged,
                    label = { Text(stringResource(R.string.label_place)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(onNext = { descriptionFocusRequester.requestFocus() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(placeFocusRequester)
                        .onFocusChanged { isPlaceFocused = it.isFocused },
                )

                if (showsPlaceSuggestions) {
                    PlaceSuggestionList(
                        suggestions = placeSuggestions,
                        onSelected = { suggestion ->
                            onPlaceSuggestionSelected(suggestion)
                            descriptionFocusRequester.requestFocus()
                        },
                    )
                }
            }

            OutlinedTextField(
                value = uiState.description,
                onValueChange = onDescriptionChanged,
                label = { Text(stringResource(R.string.label_description)) },
                maxLines = 3,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        // Tudo preenchido: "Concluir" já salva. Senão, só fecha o teclado.
                        if (uiState.isFormValid && !uiState.isSaving) {
                            onSaveClicked()
                        } else {
                            keyboardController?.hide()
                        }
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(descriptionFocusRequester),
            )
        }
    }
}

/** Barra fixa embaixo com o botão "Salvar"; sobe junto com o teclado. */
@Composable
internal fun SaveBar(
    label: String,
    enabled: Boolean,
    isSaving: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        tonalElevation = 3.dp,
        modifier = modifier.imePadding(),
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .heightIn(min = 48.dp),
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(18.dp),
                )
            }
            Text(label)
        }
    }
}

// region Preview

@Preview(showBackground = true, heightDp = 1000)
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
            onPlaceSuggestionSelected = {},
            onDescriptionChanged = {},
            onSaveClicked = {},
            today = uiState.date,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SaveBarPreview(
    @PreviewParameter(AddExpenseUiStatePreviewParameterProvider::class) uiState: AddExpenseUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        SaveBar(label = stringResource(R.string.action_save), enabled = uiState.isFormValid, isSaving = uiState.isSaving, onClick = {})
    }
}

// endregion
