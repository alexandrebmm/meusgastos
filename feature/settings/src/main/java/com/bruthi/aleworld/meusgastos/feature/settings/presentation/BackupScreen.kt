package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.BackupUiStatePreviewParameterProvider

/**
 * Tela "Backup" (aberta pelas Configurações). "Exportar" abre o seletor do Android para
 * criar o arquivo (no celular, no Google Drive...); "Importar" abre o seletor para escolher
 * um backup e pede a confirmação antes de trocar os dados.
 */
@Composable
fun BackupScreen(
    onBack: () -> Unit,
    viewModel: BackupViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(BACKUP_MIME_TYPE),
        viewModel::onExportFileChosen,
    )
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
        viewModel::onImportFileChosen,
    )

    BackupContent(
        uiState = uiState,
        onBack = onBack,
        onExportClick = { exportLauncher.launch(backupFileName()) },
        // Alguns seletores não reconhecem .json como application/json: aceita qualquer texto.
        onImportClick = { importLauncher.launch(arrayOf(BACKUP_MIME_TYPE, "text/*", "application/octet-stream")) },
        onImportConfirmed = viewModel::onImportConfirmed,
        onImportDismissed = viewModel::onImportDismissed,
        onMessageShown = viewModel::onMessageShown,
    )
}

private const val BACKUP_MIME_TYPE = "application/json"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BackupContent(
    uiState: BackupUiState,
    onBack: () -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    onImportConfirmed: () -> Unit,
    onImportDismissed: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Backup") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            if (uiState.isWorking) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Text(
                text = "Algumas coisas só existem neste celular: os gastos recorrentes, os " +
                    "orçamentos, quanto cada pessoa deve devolver nos ressarcimentos e os gastos " +
                    "que ainda não foram para a planilha. O backup guarda tudo isso (e os gastos " +
                    "do celular) num arquivo, para levar para outro celular ou restaurar depois.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "A senha da planilha não vai no backup: no celular novo, configure-a de novo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onExportClick,
                enabled = !uiState.isWorking,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("Exportar backup")
            }
            OutlinedButton(
                onClick = onImportClick,
                enabled = !uiState.isWorking,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("Importar backup")
            }
        }
    }

    uiState.pendingImport?.let { pending ->
        AlertDialog(
            onDismissRequest = onImportDismissed,
            title = { Text("Importar backup?") },
            text = { Text(pending.summary.importConfirmationText()) },
            confirmButton = { TextButton(onClick = onImportConfirmed) { Text("Importar") } },
            dismissButton = { TextButton(onClick = onImportDismissed) { Text("Cancelar") } },
        )
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun BackupContentPreview(
    @PreviewParameter(BackupUiStatePreviewParameterProvider::class) uiState: BackupUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        BackupContent(
            uiState = uiState,
            onBack = {},
            onExportClick = {},
            onImportClick = {},
            onImportConfirmed = {},
            onImportDismissed = {},
            onMessageShown = {},
        )
    }
}

// endregion
