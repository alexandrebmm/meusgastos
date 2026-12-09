package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTag
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTagDefaults
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.ColoredItemRowPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.ColoredItemRowPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.ColoredItemsDialogPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.ColoredItemsDialogPreviewParameterProvider

/**
 * Popup de uma lista editável (ex.: "Áreas" ou "Formas"): todos os [items], na ordem da
 * planilha, cada um com a etiqueta colorida e a lixeira. Remover e adicionar gravam
 * primeiro na planilha (aba Configurações), por isso precisam de internet; um item com
 * gastos não pode ser removido. O botão [addLabel] (ex.: "Nova Área") abre o popup de
 * criação por cima deste.
 */
@Composable
internal fun ColoredItemsDialog(
    title: String,
    description: String,
    addLabel: String,
    state: ColoredItemsDialogState,
    items: List<ColoredItem>,
    onAddClick: () -> Unit,
    onRemove: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = { if (!state.isRemoving) onDismiss() },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyColumn(modifier = Modifier.heightIn(max = ITEM_LIST_MAX_HEIGHT)) {
                    items(items, key = { it.name }) { item ->
                        ColoredItemRow(
                            item = item,
                            isRemoving = state.removingName == item.name,
                            removeEnabled = !state.isRemoving,
                            onRemove = { onRemove(item.name) },
                        )
                    }
                }
                state.errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, enabled = !state.isRemoving) { Text("Fechar") }
        },
        dismissButton = {
            TextButton(onClick = onAddClick, enabled = !state.isRemoving) { Text(addLabel) }
        },
        modifier = modifier,
    )
}

/** Um item do popup: etiqueta colorida à esquerda e a lixeira (ou o progresso) à direita. */
@Composable
internal fun ColoredItemRow(
    item: ColoredItem,
    isRemoving: Boolean,
    removeEnabled: Boolean,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.weight(1f)) {
            ColorTag(
                label = item.name,
                colors = FieldColors(Color(item.backgroundColor), Color(item.contentColor)),
                textStyle = MaterialTheme.typography.bodyLarge,
                contentPadding = ColorTagDefaults.LargePadding,
            )
        }
        if (isRemoving) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        } else {
            IconButton(onClick = onRemove, enabled = removeEnabled) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Remover ${item.name}",
                )
            }
        }
    }
}

private val ITEM_LIST_MAX_HEIGHT = 360.dp

// region Preview

@Preview(showBackground = true)
@Composable
private fun ColoredItemsDialogPreview(
    @PreviewParameter(ColoredItemsDialogPreviewParameterProvider::class) data: ColoredItemsDialogPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        ColoredItemsDialog(
            title = data.title,
            description = data.description,
            addLabel = data.addLabel,
            state = data.state,
            items = data.items,
            onAddClick = {},
            onRemove = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ColoredItemRowPreview(
    @PreviewParameter(ColoredItemRowPreviewParameterProvider::class) data: ColoredItemRowPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        ColoredItemRow(
            item = data.item,
            isRemoving = data.isRemoving,
            removeEnabled = data.removeEnabled,
            onRemove = {},
        )
    }
}

// endregion
