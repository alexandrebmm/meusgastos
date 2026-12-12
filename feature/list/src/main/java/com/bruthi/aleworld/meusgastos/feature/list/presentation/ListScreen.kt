package com.bruthi.aleworld.meusgastos.feature.list.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncState
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.HideAmountsAction
import com.bruthi.aleworld.meusgastos.core.ui.component.LabeledDropdown
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.icon.ExpenseIcons
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.ListUiStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.TotalBarPreviewData
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.TotalBarPreviewParameterProvider
import java.time.YearMonth

/**
 * Tela "Listar": gastos do mês escolhido e o total.
 *
 * [requestedMonth] é o mês tocado na tela "Detalhes": ele é selecionado uma única vez,
 * quando a tela abre. A marca fica num rememberSaveable, para que girar o celular não
 * desfaça uma troca de mês feita depois pelo usuário.
 *
 * [onEditExpense] abre a tela "Editar despesa" do gasto (botão "Editar" dos detalhes).
 */
@Composable
fun ListScreen(
    modifier: Modifier = Modifier,
    requestedMonth: YearMonth? = null,
    onEditExpense: (Long) -> Unit = {},
    viewModel: ListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var requestedMonthHandled by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(requestedMonth) {
        if (requestedMonth != null && !requestedMonthHandled) {
            viewModel.onMonthSelected(requestedMonth)
            requestedMonthHandled = true
        }
    }

    ListContent(
        uiState = uiState,
        onMonthSelected = viewModel::onMonthSelected,
        onSyncClick = viewModel::onSyncClick,
        onRetryRejectedClick = viewModel::onRetryRejectedClick,
        onDiscardRejectedClick = viewModel::onDiscardRejectedClick,
        onHideAmountsToggle = viewModel::onHideAmountsToggle,
        onFilterClick = viewModel::onFilterClick,
        onFilterPaymentMethodToggle = viewModel::onFilterPaymentMethodToggle,
        onFilterCategoryToggle = viewModel::onFilterCategoryToggle,
        onFilterShowReimbursementsToggle = viewModel::onFilterShowReimbursementsToggle,
        onFilterClear = viewModel::onFilterClear,
        onFilterDismiss = viewModel::onFilterDismiss,
        onFilterApply = viewModel::onFilterApply,
        onExpenseClick = viewModel::onExpenseClick,
        onDetailAmountChange = viewModel::onDetailAmountChange,
        onDetailPaymentMethodChange = viewModel::onDetailPaymentMethodChange,
        onDetailDismiss = viewModel::onDetailDismiss,
        onSettleReimbursement = viewModel::onSettleReimbursement,
        onEditExpense = { id ->
            viewModel.onDetailDismiss()
            onEditExpense(id)
        },
        modifier = modifier,
    )
}

/**
 * Conteúdo sem ViewModel. O menu de meses (em cima) e o total (embaixo, à direita) ficam
 * fixos; só a lista de gastos rola. Na barra superior, um botão força a sincronização do
 * mês exibido (vira um indicador de progresso enquanto ela roda) e o outro abre o filtro
 * por Forma e/ou Área. Com filtro, embaixo à esquerda aparece a soma do que está sendo
 * exibido e o quanto ela representa do total do mês. Tocar num gasto abre os detalhes
 * (e, se for um ressarcimento sem valor, permite marcá-lo como ressarcido).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ListContent(
    uiState: ListUiState,
    onMonthSelected: (YearMonth) -> Unit,
    onSyncClick: () -> Unit,
    onHideAmountsToggle: () -> Unit,
    onFilterClick: () -> Unit,
    onFilterPaymentMethodToggle: (PaymentMethod) -> Unit,
    onFilterCategoryToggle: (ExpenseCategory) -> Unit,
    onFilterShowReimbursementsToggle: () -> Unit,
    onFilterClear: () -> Unit,
    onFilterDismiss: () -> Unit,
    onFilterApply: () -> Unit,
    onExpenseClick: (Expense) -> Unit,
    onDetailAmountChange: (String) -> Unit,
    onDetailPaymentMethodChange: (PaymentMethod) -> Unit,
    onDetailDismiss: () -> Unit,
    onSettleReimbursement: () -> Unit,
    modifier: Modifier = Modifier,
    onEditExpense: (Long) -> Unit = {},
    onRetryRejectedClick: () -> Unit = {},
    onDiscardRejectedClick: () -> Unit = {},
) {
    var monthMenuExpanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.list_title)) },
                actions = {
                    SyncAction(isSyncing = uiState.isSyncing, onClick = onSyncClick)
                    HideAmountsAction(hidden = uiState.hideAmounts, onClick = onHideAmountsToggle)
                    FilterAction(isActive = uiState.filter.isActive, onClick = onFilterClick)
                },
            )
        },
        bottomBar = {
            TotalBar(
                total = uiState.total.toEuroLabel(hidden = uiState.hideAmounts),
                filteredSummary = uiState.filteredSummary(),
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            LabeledDropdown(
                label = stringResource(R.string.list_month),
                options = uiState.months,
                selected = uiState.selectedMonth,
                optionLabel = { it.toMonthLabel() },
                onSelected = onMonthSelected,
                expanded = monthMenuExpanded,
                onExpandedChange = { monthMenuExpanded = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            val syncStatus = uiState.syncStatus
            if (syncStatus.failedOperationCount > 0) {
                RejectedOperationsBanner(
                    status = syncStatus,
                    onRetryClick = onRetryRejectedClick,
                    onDiscardClick = onDiscardRejectedClick,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            if (syncStatus.pendingCount > 0 || syncStatus.state == SyncState.FAILED) {
                SyncStatusBanner(
                    status = syncStatus,
                    onRetryClick = onSyncClick,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            if (uiState.visibleExpenses.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    Text(
                        text = when {
                            uiState.expenses.isNotEmpty() -> stringResource(R.string.list_empty_filtered)
                            // Mês que só estava na planilha: a aba está sendo baixada.
                            uiState.isSyncing -> stringResource(R.string.list_downloading)
                            else -> stringResource(R.string.list_empty)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    items(uiState.visibleExpenses, key = { it.id }) { expense ->
                        ExpenseRow(
                            expense = expense,
                            hideAmount = uiState.hideAmounts,
                            onClick = { onExpenseClick(expense) },
                        )
                    }
                }
            }
        }
    }

    uiState.filterDialog?.let { draft ->
        FilterDialog(
            filter = draft,
            paymentMethods = uiState.paymentMethods,
            categories = uiState.categories,
            onPaymentMethodToggle = onFilterPaymentMethodToggle,
            onCategoryToggle = onFilterCategoryToggle,
            onShowReimbursementsToggle = onFilterShowReimbursementsToggle,
            onClear = onFilterClear,
            onDismiss = onFilterDismiss,
            onApply = onFilterApply,
        )
    }

    uiState.detail?.let { detailState ->
        ExpenseDetailDialog(
            state = detailState,
            paymentMethods = uiState.paymentMethods,
            hideAmounts = uiState.hideAmounts,
            onAmountChange = onDetailAmountChange,
            onPaymentMethodChange = onDetailPaymentMethodChange,
            onDismiss = onDetailDismiss,
            onSettle = onSettleReimbursement,
            onEdit = { onEditExpense(detailState.expense.id) },
        )
    }
}

/**
 * "€ 123,45 (12,3%)" com filtro ativo; null sem filtro. Com "Ocultar valores", o valor
 * vira "€ •,••" e fica só o percentual.
 */
private fun ListUiState.filteredSummary(): String? {
    if (!filter.isActive) return null
    val percentage = filteredPercentage?.let { " (${it.toPercentLabel()})" }.orEmpty()
    return filteredTotal.toEuroLabel(hidden = hideAmounts) + percentage
}

/**
 * Botão de filtrar da barra superior. Com filtro aplicado, o ícone fica na cor de
 * destaque do tema.
 */
@Composable
internal fun FilterAction(
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = ExpenseIcons.FilterList,
            contentDescription = stringResource(if (isActive) R.string.list_filter_active else R.string.list_filter),
            tint = if (isActive) {
                MaterialTheme.colorScheme.primary
            } else {
                LocalContentColor.current
            },
        )
    }
}

/**
 * Botão de sincronizar da barra superior. Enquanto a sincronização roda, mostra um
 * indicador de progresso no lugar do ícone (e o botão fica desativado).
 */
@Composable
internal fun SyncAction(
    isSyncing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, enabled = !isSyncing, modifier = modifier) {
        if (isSyncing) {
            CircularProgressIndicator(
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.list_sync),
            )
        }
    }
}

/**
 * Barra fixa embaixo: à direita o total do mês; à esquerda, com filtro, [filteredSummary]
 * (soma do que está sendo exibido e o percentual do total).
 */
@Composable
internal fun TotalBar(
    total: String,
    filteredSummary: String?,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = filteredSummary.orEmpty(),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.list_total, total),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun ListContentPreview(
    @PreviewParameter(ListUiStatePreviewParameterProvider::class) uiState: ListUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        ListContent(
            uiState = uiState,
            onMonthSelected = {},
            onSyncClick = {},
            onHideAmountsToggle = {},
            onFilterClick = {},
            onFilterPaymentMethodToggle = {},
            onFilterCategoryToggle = {},
            onFilterShowReimbursementsToggle = {},
            onFilterClear = {},
            onFilterDismiss = {},
            onFilterApply = {},
            onExpenseClick = {},
            onDetailAmountChange = {},
            onDetailPaymentMethodChange = {},
            onDetailDismiss = {},
            onSettleReimbursement = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SyncActionPreview(
    @PreviewParameter(ListUiStatePreviewParameterProvider::class) uiState: ListUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        SyncAction(isSyncing = uiState.isSyncing, onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun FilterActionPreview(
    @PreviewParameter(ListUiStatePreviewParameterProvider::class) uiState: ListUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        FilterAction(isActive = uiState.filter.isActive, onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun TotalBarPreview(
    @PreviewParameter(TotalBarPreviewParameterProvider::class) data: TotalBarPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        TotalBar(total = data.total, filteredSummary = data.filteredSummary)
    }
}

// endregion
