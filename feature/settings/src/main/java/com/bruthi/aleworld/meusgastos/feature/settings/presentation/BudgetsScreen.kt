package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.model.BUDGET_WARNING_PERCENT
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.BudgetProgressRow
import com.bruthi.aleworld.meusgastos.core.ui.component.CategoryTag
import com.bruthi.aleworld.meusgastos.core.ui.component.CurrencyTextField
import com.bruthi.aleworld.meusgastos.core.ui.component.HideAmountsAction
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.BudgetsUiStatePreviewParameterProvider
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Tela "Orçamentos" (aberta pelas Configurações). [onBack] volta para as Configurações. */
@Composable
fun BudgetsScreen(
    onBack: () -> Unit,
    viewModel: BudgetsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BudgetsContent(
        uiState = uiState,
        onBack = onBack,
        onItemClick = { viewModel.onItemClick(it.category) },
        onHideAmountsToggle = viewModel::onHideAmountsToggle,
        onDialogAmountChange = viewModel::onDialogAmountChange,
        onDialogDismiss = viewModel::onDialogDismiss,
        onDialogSave = viewModel::onDialogSave,
        onDialogRemove = viewModel::onDialogRemove,
    )
}

/**
 * Uma linha por Área: com orçamento, a barra de progresso do mês atual
 * ([BudgetProgressRow]); sem, a etiqueta e "Sem limite". Tocar abre o popup do limite.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BudgetsContent(
    uiState: BudgetsUiState,
    onBack: () -> Unit,
    onItemClick: (BudgetItem) -> Unit,
    onHideAmountsToggle: () -> Unit,
    onDialogAmountChange: (String) -> Unit,
    onDialogDismiss: () -> Unit,
    onDialogSave: () -> Unit,
    onDialogRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_budgets)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = { HideAmountsAction(hidden = uiState.hideAmounts, onClick = onHideAmountsToggle) },
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        LazyColumn(
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            item {
                Text(
                    text = stringResource(
                        R.string.budgets_description,
                        uiState.month.toMonthYearLabel(),
                        BUDGET_WARNING_PERCENT,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
            items(uiState.items, key = { it.category.name }) { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onItemClick(item) }
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    val progress = item.progress
                    if (progress != null) {
                        BudgetProgressRow(progress = progress, hideAmounts = uiState.hideAmounts)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.weight(1f)) { CategoryTag(category = item.category) }
                            Text(
                                text = stringResource(R.string.budgets_no_limit),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                HorizontalDivider()
            }
        }
    }

    uiState.dialog?.let { dialog ->
        AlertDialog(
            onDismissRequest = onDialogDismiss,
            title = { Text(stringResource(R.string.budgets_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CategoryTag(category = dialog.category)
                    CurrencyTextField(
                        label = stringResource(R.string.budgets_limit_per_month),
                        value = dialog.amountText,
                        onValueChange = onDialogAmountChange,
                        showEmptyMask = false,
                        supportingText = stringResource(R.string.budgets_empty_means_no_limit),
                        imeAction = ImeAction.Done,
                        onImeAction = onDialogSave,
                    )
                }
            },
            confirmButton = { TextButton(onClick = onDialogSave) { Text(stringResource(R.string.action_save)) } },
            dismissButton = {
                Row {
                    if (dialog.hasBudget) {
                        TextButton(onClick = onDialogRemove) { Text(stringResource(R.string.action_remove)) }
                    }
                    TextButton(onClick = onDialogDismiss) { Text(stringResource(R.string.action_cancel)) }
                }
            },
        )
    }
}

private val PtBr = Locale("pt", "BR")

/** "Dezembro/2026". */
private fun java.time.YearMonth.toMonthYearLabel(): String =
    format(DateTimeFormatter.ofPattern("MMMM/yyyy", PtBr)).replaceFirstChar { it.titlecase(PtBr) }

// region Preview

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun BudgetsContentPreview(
    @PreviewParameter(BudgetsUiStatePreviewParameterProvider::class) uiState: BudgetsUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        BudgetsContent(
            uiState = uiState,
            onBack = {},
            onItemClick = {},
            onHideAmountsToggle = {},
            onDialogAmountChange = {},
            onDialogDismiss = {},
            onDialogSave = {},
            onDialogRemove = {},
        )
    }
}

// endregion
