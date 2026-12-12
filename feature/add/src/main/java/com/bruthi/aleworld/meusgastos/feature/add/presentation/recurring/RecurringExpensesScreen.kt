package com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.CategoryTag
import com.bruthi.aleworld.meusgastos.core.ui.component.PaymentMethodTag
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringMode
import com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring.dataprovider.RecurringExpensesUiStatePreviewParameterProvider

/**
 * Tela "Gastos recorrentes" (aberta pelas Configurações): a lista, pelo dia do mês. Tocar
 * num item abre a edição; o "+" cadastra um novo.
 */
@Composable
fun RecurringExpensesScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: RecurringExpensesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecurringExpensesContent(uiState = uiState, onBack = onBack, onAdd = onAdd, onEdit = onEdit)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecurringExpensesContent(
    uiState: RecurringExpensesUiState,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.recurring_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.recurring_new))
            }
        },
        modifier = modifier,
    ) { paddingValues ->
        val recurringExpenses = uiState.items
        when {
            recurringExpenses == null -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                CircularProgressIndicator()
            }
            recurringExpenses.isEmpty() -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(32.dp),
            ) {
                Text(
                    text = stringResource(R.string.recurring_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(bottom = 88.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                items(recurringExpenses, key = { it.id }) { item ->
                    RecurringExpenseRow(item = item, onClick = { onEdit(item.id) })
                    HorizontalDivider()
                }
            }
        }
    }
}

/** Uma linha: o dia num círculo, Local, Descrição, etiquetas, valor e o que o app faz. */
@Composable
private fun RecurringExpenseRow(
    item: RecurringExpense,
    onClick: () -> Unit,
) {
    ListItem(
        leadingContent = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = item.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium)
                }
            }
        },
        headlineContent = {
            Text(text = item.place, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = item.description, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CategoryTag(category = item.category)
                    PaymentMethodTag(paymentMethod = item.paymentMethod)
                }
            }
        },
        trailingContent = {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.amount?.toEuroLabel() ?: "—",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(item.mode.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

/** Texto curto do que o app faz no dia. */
@get:StringRes
internal val RecurringMode.labelRes: Int
    get() = when (this) {
        RecurringMode.AUTO -> R.string.recurring_mode_auto_short
        RecurringMode.REMIND -> R.string.recurring_mode_remind_short
    }

// region Preview

@Preview(showBackground = true)
@Composable
private fun RecurringExpensesContentPreview(
    @PreviewParameter(RecurringExpensesUiStatePreviewParameterProvider::class) uiState: RecurringExpensesUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        RecurringExpensesContent(uiState = uiState, onBack = {}, onAdd = {}, onEdit = {})
    }
}

// endregion
