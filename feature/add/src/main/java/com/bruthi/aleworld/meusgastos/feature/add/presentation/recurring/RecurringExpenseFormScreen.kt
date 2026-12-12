package com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.color.colors
import com.bruthi.aleworld.meusgastos.core.ui.component.CurrencyTextField
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringMode
import com.bruthi.aleworld.meusgastos.feature.add.presentation.add.SaveBar
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.ColoredChipGroup
import com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring.dataprovider.RecurringExpenseFormUiStatePreviewParameterProvider
import kotlinx.coroutines.flow.collectLatest

/**
 * Cadastrar ([id] null) ou editar um gasto recorrente. Ao salvar, o app pede a permissão de
 * notificações (Android 13+), usada para avisar dos lançamentos e dos lembretes; salva
 * mesmo se ela for negada.
 */
@Composable
fun RecurringExpenseFormScreen(
    id: Long?,
    onBack: () -> Unit,
    viewModel: RecurringExpenseFormViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var started by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(id) {
        if (!started) {
            viewModel.start(id)
            started = true
        }
    }
    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                RecurringExpenseFormEvent.Done -> onBack()
            }
        }
    }

    // Com ou sem a permissão, o gasto recorrente é salvo.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { viewModel.onSaveClicked() }

    RecurringExpenseFormContent(
        uiState = uiState,
        onBack = onBack,
        onModeChanged = viewModel::onModeChanged,
        onDayChanged = viewModel::onDayChanged,
        onAmountChanged = viewModel::onAmountChanged,
        onPaymentMethodChanged = viewModel::onPaymentMethodChanged,
        onCategoryChanged = viewModel::onCategoryChanged,
        onPlaceChanged = viewModel::onPlaceChanged,
        onDescriptionChanged = viewModel::onDescriptionChanged,
        onSaveClicked = {
            val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            if (needsPermission) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onSaveClicked()
            }
        },
        onDeleteClicked = viewModel::onDeleteClicked,
        onDeleteDismissed = viewModel::onDeleteDismissed,
        onDeleteConfirmed = viewModel::onDeleteConfirmed,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun RecurringExpenseFormContent(
    uiState: RecurringExpenseFormUiState,
    onBack: () -> Unit,
    onModeChanged: (RecurringMode) -> Unit,
    onDayChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onPaymentMethodChanged: (PaymentMethod) -> Unit,
    onCategoryChanged: (ExpenseCategory) -> Unit,
    onPlaceChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onSaveClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    onDeleteDismissed: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAllCategories by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (uiState.isNew) R.string.recurring_new else R.string.recurring_edit))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (!uiState.isNew && !uiState.notFound) {
                        IconButton(onClick = onDeleteClicked) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (!uiState.isLoading && !uiState.notFound) {
                SaveBar(
                    label = stringResource(R.string.action_save),
                    enabled = uiState.isFormValid && !uiState.isSaving,
                    isSaving = uiState.isSaving,
                    onClick = onSaveClicked,
                )
            }
        },
        modifier = modifier,
    ) { paddingValues ->
        when {
            uiState.isLoading -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                CircularProgressIndicator()
            }
            uiState.notFound -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(32.dp),
            ) {
                Text(stringResource(R.string.recurring_not_found), style = MaterialTheme.typography.bodyLarge)
            }
            else -> Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                ModeSelector(mode = uiState.mode, onModeChanged = onModeChanged)

                OutlinedTextField(
                    value = uiState.dayText,
                    onValueChange = onDayChanged,
                    label = { Text(stringResource(R.string.recurring_day_of_month)) },
                    singleLine = true,
                    isError = uiState.isDayError,
                    supportingText = {
                        Text(
                            when {
                                uiState.isDayError -> stringResource(R.string.recurring_day_error)
                                (uiState.day ?: 0) > 28 -> stringResource(R.string.recurring_day_short_months)
                                else -> stringResource(R.string.recurring_day_every_month)
                            },
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                CurrencyTextField(
                    label = stringResource(
                        if (uiState.requiresAmount) R.string.label_amount else R.string.label_amount_optional,
                    ),
                    value = uiState.amountText,
                    onValueChange = onAmountChanged,
                    showEmptyMask = false,
                    supportingText = if (uiState.requiresAmount) null else stringResource(R.string.recurring_amount_hint),
                    imeAction = ImeAction.Next,
                )

                ColoredChipGroup(
                    label = stringResource(R.string.label_payment_method),
                    options = uiState.paymentMethods,
                    selected = uiState.paymentMethod,
                    optionLabel = PaymentMethod::label,
                    optionColors = { it.colors() },
                    onSelected = onPaymentMethodChanged,
                )

                ColoredChipGroup(
                    label = stringResource(R.string.label_category),
                    options = uiState.orderedCategories,
                    collapsedOptions = uiState.shortcutCategories,
                    expanded = showAllCategories,
                    onExpandedChange = { showAllCategories = it },
                    selected = uiState.category,
                    optionLabel = ExpenseCategory::label,
                    optionColors = { it.colors() },
                    onSelected = onCategoryChanged,
                )

                OutlinedTextField(
                    value = uiState.place,
                    onValueChange = onPlaceChanged,
                    label = { Text(stringResource(R.string.label_place)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = onDescriptionChanged,
                    label = { Text(stringResource(R.string.label_description)) },
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (uiState.showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = onDeleteDismissed,
            title = { Text(stringResource(R.string.recurring_delete_title)) },
            text = {
                Text(stringResource(R.string.recurring_delete_message, uiState.place))
            },
            confirmButton = { TextButton(onClick = onDeleteConfirmed) { Text(stringResource(R.string.action_delete)) } },
            dismissButton = { TextButton(onClick = onDeleteDismissed) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

/** "Lançar sozinho" ou "Só lembrar", com uma linha explicando a escolha. */
@Composable
private fun ModeSelector(
    mode: RecurringMode,
    onModeChanged: (RecurringMode) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.recurring_on_the_day),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mode == RecurringMode.AUTO,
                onClick = { onModeChanged(RecurringMode.AUTO) },
                label = { Text(stringResource(R.string.recurring_mode_auto)) },
            )
            FilterChip(
                selected = mode == RecurringMode.REMIND,
                onClick = { onModeChanged(RecurringMode.REMIND) },
                label = { Text(stringResource(R.string.recurring_mode_remind)) },
            )
        }
        Text(
            text = when (mode) {
                RecurringMode.AUTO -> stringResource(R.string.recurring_mode_auto_explanation)
                RecurringMode.REMIND -> stringResource(R.string.recurring_mode_remind_explanation)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// region Preview

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun RecurringExpenseFormContentPreview(
    @PreviewParameter(RecurringExpenseFormUiStatePreviewParameterProvider::class)
    uiState: RecurringExpenseFormUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        RecurringExpenseFormContent(
            uiState = uiState,
            onBack = {},
            onModeChanged = {},
            onDayChanged = {},
            onAmountChanged = {},
            onPaymentMethodChanged = {},
            onCategoryChanged = {},
            onPlaceChanged = {},
            onDescriptionChanged = {},
            onSaveClicked = {},
            onDeleteClicked = {},
            onDeleteDismissed = {},
            onDeleteConfirmed = {},
        )
    }
}

// endregion
