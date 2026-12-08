package com.bruthi.aleworld.meusgastos.feature.list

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.ui.component.LabeledDropdown
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.list.dataprovider.ListUiStatePreviewParameterProvider
import java.time.YearMonth

/** Tela "Listar": gastos do mês escolhido e o total. */
@Composable
fun ListScreen(
    modifier: Modifier = Modifier,
    viewModel: ListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ListContent(
        uiState = uiState,
        onMonthSelected = viewModel::onMonthSelected,
        onSyncClick = viewModel::onSyncClick,
        modifier = modifier,
    )
}

/**
 * Conteúdo sem ViewModel. O menu de meses (em cima) e o total (embaixo, à direita) ficam
 * fixos; só a lista de gastos rola. O botão da barra superior força a sincronização do
 * mês exibido; enquanto ela roda, o botão vira um indicador de progresso.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ListContent(
    uiState: ListUiState,
    onMonthSelected: (YearMonth) -> Unit,
    onSyncClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var monthMenuExpanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Listagem do mês") },
                actions = {
                    SyncAction(isSyncing = uiState.isSyncing, onClick = onSyncClick)
                },
            )
        },
        bottomBar = { TotalBar(total = uiState.total.toEuroLabel()) },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            LabeledDropdown(
                label = "Mês",
                options = uiState.months,
                selected = uiState.selectedMonth,
                optionLabel = { it.toMonthLabel() },
                onSelected = onMonthSelected,
                expanded = monthMenuExpanded,
                onExpandedChange = { monthMenuExpanded = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (uiState.expenses.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    Text(
                        text = "Nenhum gasto neste mês.",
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
                    items(uiState.expenses, key = { it.id }) { expense ->
                        ExpenseRow(expense = expense)
                    }
                }
            }
        }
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
                contentDescription = "Sincronizar com a planilha",
            )
        }
    }
}

/** Barra fixa embaixo com o total do mês, alinhado à direita. */
@Composable
internal fun TotalBar(
    total: String,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.End,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = "Total: $total",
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
private fun TotalBarPreview(
    @PreviewParameter(ListUiStatePreviewParameterProvider::class) uiState: ListUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        TotalBar(total = uiState.total.toEuroLabel())
    }
}

// endregion
