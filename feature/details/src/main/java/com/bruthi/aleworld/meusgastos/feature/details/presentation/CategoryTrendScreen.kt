package com.bruthi.aleworld.meusgastos.feature.details.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.CategoryTag
import com.bruthi.aleworld.meusgastos.core.ui.component.HideAmountsAction
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.CategoryTrend
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.MonthAmount
import com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider.CategoryTrendUiStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider.PreviewCurrentMonth
import java.time.YearMonth

/**
 * Tela "Evolução por Área": escolha da Área e do período (6 ou 12 meses), a frase da
 * tendência, o gráfico de linhas e a lista mês a mês. [categoryName] é a Área inicial (ex.:
 * a tocada no "Resumo do mês"); null começa pela primeira. [onMonthClick] leva para a
 * "Listar" um mês sem dados no celular, para sincronizá-lo.
 */
@Composable
fun CategoryTrendScreen(
    categoryName: String?,
    onBack: () -> Unit,
    onMonthClick: (YearMonth) -> Unit,
    viewModel: CategoryTrendViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(categoryName) { viewModel.start(categoryName) }

    CategoryTrendContent(
        uiState = uiState,
        onBack = onBack,
        onCategorySelected = viewModel::onCategorySelected,
        onMonthCountSelected = viewModel::onMonthCountSelected,
        onMonthClick = onMonthClick,
        onHideAmountsToggle = viewModel::onHideAmountsToggle,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CategoryTrendContent(
    uiState: CategoryTrendUiState,
    onBack: () -> Unit,
    onCategorySelected: (ExpenseCategory) -> Unit,
    onMonthCountSelected: (Int) -> Unit,
    onMonthClick: (YearMonth) -> Unit,
    onHideAmountsToggle: () -> Unit,
    modifier: Modifier = Modifier,
    currentMonth: YearMonth = YearMonth.now(),
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.trend_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    HideAmountsAction(hidden = uiState.hideAmounts, onClick = onHideAmountsToggle)
                },
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        val trend = uiState.trend?.takeIf { it.category.name == uiState.category?.name && it.months.size == uiState.monthCount }
        when {
            !uiState.isLoading && uiState.category == null -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(32.dp),
            ) {
                Text(
                    text = stringResource(R.string.trend_no_categories),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            else -> Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
            ) {
                CategorySelector(
                    categories = uiState.categories,
                    selected = uiState.category,
                    onSelected = onCategorySelected,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    TrendPeriods.forEach { count ->
                        FilterChip(
                            selected = uiState.monthCount == count,
                            onClick = { onMonthCountSelected(count) },
                            label = { Text(pluralStringResource(R.plurals.trend_period_months, count, count)) },
                        )
                    }
                }
                if (trend == null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 220.dp),
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    TrendDetails(
                        trend = trend,
                        hideAmounts = uiState.hideAmounts,
                        onMonthClick = onMonthClick,
                        currentMonth = currentMonth,
                    )
                }
            }
        }
    }
}

/** Frase da tendência, gráfico, aviso de meses sem dados e a lista mês a mês. */
@Composable
private fun TrendDetails(
    trend: CategoryTrend,
    hideAmounts: Boolean,
    onMonthClick: (YearMonth) -> Unit,
    currentMonth: YearMonth,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(horizontal = 16.dp),
    ) {
        Text(
            text = trend.trend.toTrendSentence(trend.category.name).asString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        CategoryTrendChart(trend = trend, hideAmounts = hideAmounts, currentMonth = currentMonth)
        trend.monthlyLimit?.let { limit ->
            Text(
                text = stringResource(R.string.trend_budget_line, limit.toEuroLabel(hidden = hideAmounts)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } ?: Text(
            text = stringResource(R.string.trend_current_month_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (trend.hasMissingMonths) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Text(
                    text = stringResource(R.string.trend_missing_months),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        Column {
            Text(text = stringResource(R.string.trend_month_by_month), style = MaterialTheme.typography.titleMedium)
            trend.months.asReversed().forEachIndexed { index, point ->
                if (index > 0) HorizontalDivider()
                MonthAmountRow(
                    point = point,
                    monthlyLimit = trend.monthlyLimit,
                    hideAmounts = hideAmounts,
                    isCurrentMonth = point.month == currentMonth,
                    onClick = { onMonthClick(point.month) },
                )
            }
        }
    }
}

/**
 * Uma linha da lista: o mês e o gasto da Área (vermelho se passou do orçamento). Um mês
 * sem dados no celular mostra "Sincronizar em Listar" e abre a "Listar" ao ser tocado.
 */
@Composable
private fun MonthAmountRow(
    point: MonthAmount,
    monthlyLimit: java.math.BigDecimal?,
    hideAmounts: Boolean,
    isCurrentMonth: Boolean,
    onClick: () -> Unit,
) {
    val missing = point.amount == null
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(if (missing) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = if (isCurrentMonth) {
                stringResource(R.string.trend_in_progress, point.month.toMonthYearLabel())
            } else {
                point.month.toMonthYearLabel()
            },
            style = MaterialTheme.typography.bodyLarge,
            color = if (missing) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (point.amount == null) {
            Text(
                text = stringResource(R.string.trend_sync_in_list),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            val overBudget = monthlyLimit != null && point.amount > monthlyLimit
            Text(
                text = point.amount.toEuroLabel(hidden = hideAmounts),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = if (overBudget && !hideAmounts) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Etiquetas coloridas das Áreas, em linha rolável; a escolhida ganha um contorno. */
@Composable
private fun CategorySelector(
    categories: List<ExpenseCategory>,
    selected: ExpenseCategory?,
    onSelected: (ExpenseCategory) -> Unit,
) {
    val selectedIndex = categories.indexOfFirst { it.name == selected?.name }.coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(categories, key = { it.name }) { category ->
            val isSelected = category.name == selected?.name
            val shape = RoundedCornerShape(6.dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .border(
                        border = BorderStroke(
                            width = 2.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface,
                        ),
                        shape = shape,
                    )
                    .clickable { onSelected(category) }
                    .padding(4.dp),
            ) {
                CategoryTag(category = category, textStyle = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// region Preview

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun CategoryTrendContentPreview(
    @PreviewParameter(CategoryTrendUiStatePreviewParameterProvider::class) uiState: CategoryTrendUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        CategoryTrendContent(
            uiState = uiState,
            onBack = {},
            onCategorySelected = {},
            onMonthCountSelected = {},
            onMonthClick = {},
            onHideAmountsToggle = {},
            currentMonth = PreviewCurrentMonth,
        )
    }
}

// endregion
