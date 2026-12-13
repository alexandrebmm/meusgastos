package com.bruthi.aleworld.meusgastos.feature.details.presentation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.HideAmountsAction
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PersonDebt
import com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider.DetailsUiStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider.MonthlyTotalRowPreviewData
import com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider.MonthlyTotalRowPreviewParameterProvider
import java.time.YearMonth

/**
 * Tela "Detalhes": o total de cada mês. Tocar num mês com gastos no celular abre o
 * "Resumo do mês" ([onMonthSummaryClick]); num mês que só está na planilha, abre a
 * "Listar" com aquele mês ([onMonthClick]), que baixa a aba inteira.
 */
@Composable
fun DetailsScreen(
    onMonthClick: (YearMonth) -> Unit,
    onMonthSummaryClick: (YearMonth) -> Unit,
    onCategoryTrendClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is DetailsEvent.SendCharge -> context.sendDebtReminder(event.message.asString(context))
            }
        }
    }

    DetailsContent(
        uiState = uiState,
        onMonthClick = onMonthClick,
        onMonthSummaryClick = onMonthSummaryClick,
        onCategoryTrendClick = onCategoryTrendClick,
        onChargeDebt = viewModel::onChargeClick,
        onChargeAmountChange = viewModel::onChargeAmountChange,
        onChargeDismiss = viewModel::onChargeDismiss,
        onChargeConfirm = viewModel::onChargeConfirm,
        onSyncMonthClick = viewModel::onSyncMonthClick,
        onHideAmountsToggle = viewModel::onHideAmountsToggle,
        onMessageShown = viewModel::onMessageShown,
        onCloseMonthClick = viewModel::onCloseMonthClick,
        onCloseMonthDismiss = viewModel::onCloseMonthDismiss,
        onCloseMonthConfirm = viewModel::onCloseMonthConfirm,
        modifier = modifier,
    )
}

/**
 * Conteúdo sem ViewModel: uma linha por mês (o mais recente em cima), com o nome do mês e
 * o total. Um mês que só está na planilha mostra "Sincronizar" no lugar do valor até o
 * total ser trazido; depois, o valor e um botão para atualizá-lo. Um mês anterior ao atual
 * que está no celular mostra "Finalizar" (com confirmação); um mês encerrado mostra o
 * cadeado e "encerrado!".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DetailsContent(
    uiState: DetailsUiState,
    onMonthClick: (YearMonth) -> Unit,
    onMonthSummaryClick: (YearMonth) -> Unit,
    onChargeDebt: (PersonDebt) -> Unit,
    onSyncMonthClick: (YearMonth) -> Unit,
    onHideAmountsToggle: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
    onChargeAmountChange: (id: Long, text: String) -> Unit = { _, _ -> },
    onChargeDismiss: () -> Unit = {},
    onChargeConfirm: () -> Unit = {},
    onCategoryTrendClick: () -> Unit = {},
    onCloseMonthClick: (YearMonth) -> Unit = {},
    onCloseMonthDismiss: () -> Unit = {},
    onCloseMonthConfirm: () -> Unit = {},
) {
    uiState.closeMonthConfirmation?.let { month ->
        CloseMonthDialog(
            monthLabel = month.toMonthYearLabel(),
            onDismiss = onCloseMonthDismiss,
            onConfirm = onCloseMonthConfirm,
        )
    }
    uiState.chargeDialog?.let { dialog ->
        ChargeDialog(
            state = dialog,
            onAmountChange = onChargeAmountChange,
            onDismiss = onChargeDismiss,
            onConfirm = onChargeConfirm,
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it.asString(context))
            onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.nav_details)) },
                actions = {
                    HideAmountsAction(hidden = uiState.hideAmounts, onClick = onHideAmountsToggle)
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { paddingValues ->
        when {
            uiState.isLoading -> Unit
            uiState.monthlyTotals.isEmpty() -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                Text(
                    text = stringResource(R.string.details_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                item(key = "category-trend") {
                    OutlinedButton(
                        onClick = onCategoryTrendClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.details_category_trend))
                    }
                }
                if (uiState.pendingDebts.isNotEmpty()) {
                    item(key = "pending-debts") {
                        PendingDebtsCard(
                            debts = uiState.pendingDebts,
                            hideAmounts = uiState.hideAmounts,
                            onCharge = onChargeDebt,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
                itemsIndexed(
                    items = uiState.monthlyTotals,
                    key = { _, monthlyTotal -> monthlyTotal.month.toString() },
                ) { index, monthlyTotal ->
                    if (index > 0) HorizontalDivider()
                    MonthlyTotalRow(
                        monthLabel = monthlyTotal.month.toMonthYearLabel(),
                        total = monthlyTotal.total?.toEuroLabel(hidden = uiState.hideAmounts),
                        isOnDevice = monthlyTotal.isOnDevice,
                        isSyncing = monthlyTotal.month in uiState.syncingMonths,
                        isClosed = monthlyTotal.isClosed,
                        canClose = uiState.canClose(monthlyTotal),
                        onClick = {
                            if (monthlyTotal.isOnDevice) {
                                onMonthSummaryClick(monthlyTotal.month)
                            } else {
                                onMonthClick(monthlyTotal.month)
                            }
                        },
                        onSyncClick = { onSyncMonthClick(monthlyTotal.month) },
                        onCloseClick = { onCloseMonthClick(monthlyTotal.month) },
                    )
                }
            }
        }
    }
}

/**
 * Uma linha da lista: o mês à esquerda e, à direita, o total.
 *
 * A linha toda abre o "Resumo do mês" ou, para um mês só na planilha, a "Listar" ([onClick]). Sem [isOnDevice] (mês só na planilha), o nome
 * do mês fica mais apagado e, à direita, aparece "Sincronizar" enquanto [total] for null,
 * ou o total e um botão para atualizá-lo; esses botões trazem só o total (célula B1). Com
 * [isSyncing], um indicador de progresso fica no lugar do botão.
 *
 * Com [isClosed], o mês foi finalizado: embaixo do nome aparecem o cadeado e
 * "encerrado!". Com [canClose] (mês anterior ao atual, no celular e ainda aberto), o botão
 * "Finalizar" ([onCloseClick]) aparece depois do total.
 */
@Composable
internal fun MonthlyTotalRow(
    monthLabel: String,
    total: String?,
    isOnDevice: Boolean,
    isSyncing: Boolean,
    onClick: () -> Unit,
    onSyncClick: () -> Unit,
    modifier: Modifier = Modifier,
    isClosed: Boolean = false,
    canClose: Boolean = false,
    onCloseClick: () -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            // Mesma altura com ou sem botão, para as linhas não ficarem desalinhadas.
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = monthLabel,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isOnDevice) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (isClosed) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(R.string.details_month_closed_badge),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }
        if (total != null) {
            Text(
                text = total,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                modifier = Modifier.padding(start = 16.dp),
            )
        }
        when {
            canClose -> TextButton(onClick = onCloseClick, modifier = Modifier.padding(start = 8.dp)) {
                Text(stringResource(R.string.details_close_month))
            }
            isOnDevice -> Unit
            isSyncing -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(48.dp),
            ) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            }
            total == null -> OutlinedButton(
                onClick = onSyncClick,
                modifier = Modifier.padding(start = 16.dp),
            ) {
                Text(stringResource(R.string.details_sync))
            }
            else -> IconButton(onClick = onSyncClick, modifier = Modifier.padding(start = 8.dp)) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.details_refresh_total, monthLabel),
                )
            }
        }
    }
}

/**
 * Abre o WhatsApp com a cobrança ([message], ver [debtReminderMessage]) para o usuário
 * escolher o contato. Sem WhatsApp, abre o "Compartilhar" do Android com o mesmo texto.
 */
private fun Context.sendDebtReminder(message: String) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, message)
    try {
        startActivity(Intent(send).setPackage(WHATSAPP_PACKAGE))
    } catch (e: ActivityNotFoundException) {
        startActivity(Intent.createChooser(send, getString(R.string.charge_chooser_title)))
    }
}

private const val WHATSAPP_PACKAGE = "com.whatsapp"

// region Preview

@Preview(showBackground = true)
@Composable
private fun DetailsContentPreview(
    @PreviewParameter(DetailsUiStatePreviewParameterProvider::class) uiState: DetailsUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        DetailsContent(
            uiState = uiState,
            onMonthClick = {},
            onMonthSummaryClick = {},
            onChargeDebt = {},
            onSyncMonthClick = {},
            onHideAmountsToggle = {},
            onMessageShown = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MonthlyTotalRowPreview(
    @PreviewParameter(MonthlyTotalRowPreviewParameterProvider::class) data: MonthlyTotalRowPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        MonthlyTotalRow(
            monthLabel = data.monthLabel,
            total = data.total,
            isOnDevice = data.isOnDevice,
            isSyncing = data.isSyncing,
            onClick = {},
            onSyncClick = {},
            isClosed = data.isClosed,
            canClose = data.canClose,
        )
    }
}

// endregion
