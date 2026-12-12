package com.bruthi.aleworld.meusgastos.feature.details.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.color.colors
import com.bruthi.aleworld.meusgastos.core.ui.component.BudgetProgressRow
import com.bruthi.aleworld.meusgastos.core.ui.component.CategoryTag
import com.bruthi.aleworld.meusgastos.core.ui.component.HideAmountsAction
import com.bruthi.aleworld.meusgastos.core.ui.component.PaymentMethodTag
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.CategoryShare
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.MonthSummary
import com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider.MonthSummaryUiStatePreviewParameterProvider
import java.math.BigDecimal
import java.time.YearMonth

/**
 * Tela "Resumo do mês", aberta ao tocar num mês em "Detalhes": o total com a comparação
 * com o mês anterior, os orçamentos das Áreas (se houver), um gráfico de barras por Área
 * (com a variação de cada uma) e outro por Forma. "Ver gastos" abre a "Listar" com o mês ([onSeeExpenses]).
 */
@Composable
fun MonthSummaryScreen(
    month: YearMonth,
    onBack: () -> Unit,
    onSeeExpenses: (YearMonth) -> Unit,
    onCategoryClick: (ExpenseCategory) -> Unit,
    viewModel: MonthSummaryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(month) { viewModel.start(month) }

    MonthSummaryContent(
        month = month,
        uiState = uiState,
        onBack = onBack,
        onSeeExpenses = { onSeeExpenses(month) },
        onHideAmountsToggle = viewModel::onHideAmountsToggle,
        onCategoryClick = onCategoryClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MonthSummaryContent(
    month: YearMonth,
    uiState: MonthSummaryUiState,
    onBack: () -> Unit,
    onSeeExpenses: () -> Unit,
    onHideAmountsToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onCategoryClick: (ExpenseCategory) -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(month.toMonthYearLabel()) },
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
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Button(
                    onClick = onSeeExpenses,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.summary_see_expenses, month.toMonthYearLabel()))
                }
            }
        },
        modifier = modifier,
    ) { paddingValues ->
        // Enquanto o mês pedido não chega (o ViewModel pode ainda ter o anterior), carrega.
        val summary = uiState.summary?.takeIf { it.month == month }
        when {
            summary == null -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                CircularProgressIndicator()
            }
            summary.expenseCount == 0 -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(32.dp),
            ) {
                Text(
                    text = stringResource(R.string.summary_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            else -> Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                TotalCard(summary = summary, hideAmounts = uiState.hideAmounts)
                if (uiState.budgets.isNotEmpty()) {
                    ChartSection(
                        title = stringResource(R.string.summary_budgets),
                        note = stringResource(R.string.summary_budgets_note),
                    ) {
                        uiState.budgets.forEach { progress ->
                            BudgetProgressRow(progress = progress, hideAmounts = uiState.hideAmounts)
                        }
                    }
                }
                ChartSection(
                    title = stringResource(R.string.summary_by_category),
                    note = stringResource(
                        R.string.summary_tap_category,
                        if (summary.hasPreviousDetails) {
                            stringResource(R.string.summary_change_since, summary.previousMonth.toMonthYearLabel())
                        } else {
                            stringResource(R.string.summary_no_previous_details, summary.previousMonth.toMonthYearLabel())
                        },
                    ),
                ) {
                    val maxTotal = summary.byCategory.maxOfPositive { it.total }
                    summary.byCategory.forEach { share ->
                        ShareBar(
                            tag = { CategoryTag(category = share.category) },
                            barColor = share.category.colors().container,
                            fraction = share.total.fractionOf(maxTotal),
                            amount = share.total.toEuroLabel(hidden = uiState.hideAmounts),
                            share = share.shareOfMonth?.toPercentLabel(),
                            change = if (summary.hasPreviousDetails) share.changeLabel() else null,
                            onClick = { onCategoryClick(share.category) },
                        )
                    }
                }
                ChartSection(title = stringResource(R.string.summary_by_payment_method)) {
                    val maxTotal = summary.byPaymentMethod.maxOfPositive { it.total }
                    summary.byPaymentMethod.forEach { share ->
                        ShareBar(
                            tag = { PaymentMethodTag(paymentMethod = share.paymentMethod.withDisplayName()) },
                            barColor = share.paymentMethod.colors().container,
                            fraction = share.total.fractionOf(maxTotal),
                            amount = share.total.toEuroLabel(hidden = uiState.hideAmounts),
                            share = share.shareOfMonth?.toPercentLabel(),
                            change = null,
                        )
                    }
                }
            }
        }
    }
}

/** Total do mês, em destaque, e a comparação com o mês anterior. */
@Composable
private fun TotalCard(summary: MonthSummary, hideAmounts: Boolean) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.summary_total),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = summary.total.toEuroLabel(hidden = hideAmounts),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            val previousLabel = summary.previousMonth.toMonthYearLabel()
            val previousTotal = summary.previousTotal
            if (previousTotal == null) {
                Text(
                    text = stringResource(R.string.summary_no_previous_total, previousLabel),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(
                            R.string.summary_previous_total,
                            previousLabel,
                            previousTotal.toEuroLabel(hidden = hideAmounts),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    summary.totalChangePercent?.let { ChangeText(it) }
                }
            }
        }
    }
}

/** Título de um gráfico, uma linha de explicação opcional e as barras. */
@Composable
private fun ChartSection(
    title: String,
    note: String? = null,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            note?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        content()
    }
}

/**
 * Uma barra do gráfico: em cima, a etiqueta colorida (Área ou Forma), o valor, a % do mês
 * e, opcionalmente, a variação; embaixo, a barra na cor da etiqueta, proporcional ao maior
 * valor do gráfico ([fraction], de 0 a 1).
 */
@Composable
private fun ShareBar(
    tag: @Composable () -> Unit,
    barColor: Color,
    fraction: Float,
    amount: String,
    share: String?,
    change: ChangeLabel?,
    onClick: (() -> Unit)? = null,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = if (onClick != null) {
            Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(onClick = onClick)
                .padding(vertical = 4.dp)
        } else {
            Modifier
        },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.weight(1f)) { tag() }
            Text(text = amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            share?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            when (change) {
                is ChangeLabel.Percent -> ChangeText(change.value)
                ChangeLabel.New -> Text(
                    text = stringResource(R.string.summary_new),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                null -> Unit
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction)
                        .background(barColor),
                )
            }
        }
    }
}

/** "+12%" em vermelho (gastou mais) ou "−5%" em verde (gastou menos). */
@Composable
private fun ChangeText(percent: BigDecimal) {
    Text(
        text = percent.toSignedPercentLabel(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = when (percent.signum()) {
            1 -> MaterialTheme.colorScheme.error
            -1 -> SpentLessColor
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
    )
}

/** Variação de uma Área: uma porcentagem, ou "novo" (não houve gasto nela no mês anterior). */
private sealed interface ChangeLabel {
    data class Percent(val value: BigDecimal) : ChangeLabel
    data object New : ChangeLabel
}

private fun CategoryShare.changeLabel(): ChangeLabel? =
    changePercent?.let { ChangeLabel.Percent(it) }
        ?: ChangeLabel.New.takeIf { total.signum() > 0 }

/** Verde de "gastou menos", legível no tema claro e no escuro. */
private val SpentLessColor = Color(0xFF2E9E4F)

private fun <T> List<T>.maxOfPositive(selector: (T) -> BigDecimal): BigDecimal =
    maxOfOrNull(selector)?.takeIf { it.signum() > 0 } ?: BigDecimal.ZERO

/** Fração de [max] (0 a 1); zero para valores negativos ou sem máximo. */
private fun BigDecimal.fractionOf(max: BigDecimal): Float =
    if (max.signum() <= 0 || signum() <= 0) 0f else (toFloat() / max.toFloat()).coerceIn(0f, 1f)

/** A Forma, com "Sem forma" no lugar do nome vazio (gastos sem Forma). */
@Composable
private fun PaymentMethod.withDisplayName(): PaymentMethod =
    if (name.isEmpty()) copy(name = stringResource(R.string.no_payment_method)) else this

// region Preview

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun MonthSummaryContentPreview(
    @PreviewParameter(MonthSummaryUiStatePreviewParameterProvider::class) uiState: MonthSummaryUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        MonthSummaryContent(
            month = uiState.summary?.month ?: YearMonth.of(2026, 12),
            uiState = uiState,
            onBack = {},
            onSeeExpenses = {},
            onHideAmountsToggle = {},
        )
    }
}

// endregion
