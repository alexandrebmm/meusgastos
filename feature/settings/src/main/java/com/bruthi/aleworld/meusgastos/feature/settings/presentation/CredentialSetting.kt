package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.CredentialSettingPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.CredentialSettingPreviewParameterProvider

/**
 * Linha "Login   meu_login ✏️" (ou "Senha   •••••••• ✏️"): mesma proporção da linha
 * "Tema do app" — metade para o título, metade para o valor com o lápis no fim.
 */
@Composable
internal fun CredentialSetting(
    label: String,
    value: String,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(.5f),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(.5f),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.settings_change, label),
                )
            }
        }
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun CredentialSettingPreview(
    @PreviewParameter(CredentialSettingPreviewParameterProvider::class) data: CredentialSettingPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        CredentialSetting(
            label = data.label,
            value = data.value,
            onEditClick = {},
        )
    }
}

// endregion
