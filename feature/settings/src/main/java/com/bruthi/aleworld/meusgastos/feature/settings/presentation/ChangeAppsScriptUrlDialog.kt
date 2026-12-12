package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.AppsScriptUrlDialogStatePreviewParameterProvider

/**
 * Popup "URL do Apps Script": o endereço do Web App implantado na planilha (termina em
 * "/exec"). "Salvar" só fica ativo com uma URL nesse formato. "Restaurar padrão" (só
 * quando a URL veio das Configurações) volta a usar a do `local.properties`. "Copiar
 * script" copia o Code.gs de novo (ex.: para quem tocou em "Depois" no guia do primeiro
 * acesso e ainda vai criar a planilha).
 */
@Composable
internal fun ChangeAppsScriptUrlDialog(
    state: AppsScriptUrlDialogState,
    onUrlChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onRestoreDefault: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val copyToClipboard = rememberAppsScriptCopier()
    var copied by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.apps_script_url_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.apps_script_url_instructions),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = state.url,
                    onValueChange = onUrlChange,
                    label = { Text(stringResource(R.string.apps_script_url_label)) },
                    placeholder = { Text(stringResource(R.string.apps_script_url_placeholder)) },
                    isError = state.showError,
                    supportingText = if (state.showError) {
                        { Text(stringResource(R.string.apps_script_url_error)) }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (state.isValid) onConfirm() }),
                )
                Text(
                    text = stringResource(R.string.apps_script_url_no_sheet),
                    style = MaterialTheme.typography.bodySmall,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = {
                            state.appsScriptCode?.let { code -> copyToClipboard(code) { copied = true } }
                        },
                        enabled = state.appsScriptCode != null,
                    ) {
                        Text(stringResource(R.string.apps_script_copy))
                    }
                    if (copied) {
                        Text(
                            text = stringResource(R.string.apps_script_copied),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = state.isValid) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            Row {
                if (state.isCustom) {
                    TextButton(onClick = onRestoreDefault) { Text(stringResource(R.string.apps_script_restore_default)) }
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
        modifier = modifier,
    )
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun ChangeAppsScriptUrlDialogPreview(
    @PreviewParameter(AppsScriptUrlDialogStatePreviewParameterProvider::class) state: AppsScriptUrlDialogState,
) {
    MeusGastosTheme(dynamicColor = false) {
        ChangeAppsScriptUrlDialog(
            state = state,
            onUrlChange = {},
            onDismiss = {},
            onConfirm = {},
            onRestoreDefault = {},
        )
    }
}

// endregion
