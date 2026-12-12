package com.bruthi.aleworld.meusgastos.feature.list.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncState
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncStatus
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.icon.ExpenseIcons
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.SyncStatusBannerPreviewParameterProvider

/**
 * Aviso acima da lista quando há gastos esperando envio à planilha ou a última
 * sincronização falhou: quantos são, o que está acontecendo (enviando, esperando internet
 * ou o motivo da falha) e "Tentar agora". Com falha, fica na cor de erro.
 */
@Composable
internal fun SyncStatusBanner(
    status: SyncStatus,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val failed = status.state == SyncState.FAILED
    Surface(
        color = if (failed) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        ) {
            when {
                status.state == SyncState.RUNNING -> CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp),
                )
                failed -> Icon(Icons.Filled.Warning, contentDescription = null)
                else -> Icon(ExpenseIcons.CloudUpload, contentDescription = null)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = status.title(), style = MaterialTheme.typography.titleSmall)
                Text(text = status.detail(), style = MaterialTheme.typography.bodySmall)
            }
            if (status.state != SyncState.RUNNING) {
                TextButton(onClick = onRetryClick) { Text(stringResource(R.string.sync_retry_now)) }
            }
        }
    }
}

/** "1 gasto aguardando envio", "3 gastos aguardando envio" ou, sem pendentes, a falha. */
@Composable
private fun SyncStatus.title(): String = when (pendingCount) {
    0 -> stringResource(R.string.sync_failed_title)
    else -> pluralStringResource(R.plurals.sync_pending_count, pendingCount, pendingCount)
}

/** O que está acontecendo agora. */
@Composable
private fun SyncStatus.detail(): String = when (state) {
    SyncState.RUNNING -> stringResource(R.string.sync_running)
    SyncState.WAITING -> stringResource(R.string.sync_waiting)
    SyncState.FAILED -> (error ?: AppError.Unexpected).toUiText().asString()
    SyncState.IDLE -> stringResource(R.string.sync_idle)
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun SyncStatusBannerPreview(
    @PreviewParameter(SyncStatusBannerPreviewParameterProvider::class) status: SyncStatus,
) {
    MeusGastosTheme(dynamicColor = false) {
        SyncStatusBanner(status = status, onRetryClick = {})
    }
}

// endregion
