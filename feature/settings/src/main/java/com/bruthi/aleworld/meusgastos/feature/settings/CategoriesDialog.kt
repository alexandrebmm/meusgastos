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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.ui.component.CategoryTag
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTagDefaults
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.CategoriesDialogPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.CategoriesDialogPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.CategoryRowPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.CategoryRowPreviewParameterProvider

/**
 * Popup "Áreas": todas as Áreas, na ordem da planilha, cada uma com a etiqueta colorida e
 * a lixeira. Remover e adicionar gravam primeiro na planilha (aba Configurações, coluna C), por
 * isso precisam de internet; uma Área com gastos não pode ser removida. "Nova Área" abre o
 * popup de criação por cima deste.
 */
@Composable
internal fun CategoriesDialog(
    state: CategoriesDialogState,
    categories: List<ExpenseCategory>,
    onAddClick: () -> Unit,
    onRemove: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = { if (!state.isRemoving) onDismiss() },
        title = { Text("Áreas") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ficam na aba Configurações da planilha. Áreas usadas em gastos " +
                        "não podem ser removidas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyColumn(modifier = Modifier.heightIn(max = CATEGORY_LIST_MAX_HEIGHT)) {
                    items(categories, key = { it.name }) { category ->
                        CategoryRow(
                            category = category,
                            isRemoving = state.removingName == category.name,
                            removeEnabled = !state.isRemoving,
                            onRemove = { onRemove(category.name) },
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
            TextButton(onClick = onAddClick, enabled = !state.isRemoving) { Text("Nova Área") }
        },
        modifier = modifier,
    )
}

/** Uma Área do popup: etiqueta colorida à esquerda e a lixeira (ou o progresso) à direita. */
@Composable
internal fun CategoryRow(
    category: ExpenseCategory,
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
            CategoryTag(
                category = category,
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
                    contentDescription = "Remover a Área ${category.name}",
                )
            }
        }
    }
}

private val CATEGORY_LIST_MAX_HEIGHT = 360.dp

// region Preview

@Preview(showBackground = true)
@Composable
private fun CategoriesDialogPreview(
    @PreviewParameter(CategoriesDialogPreviewParameterProvider::class) data: CategoriesDialogPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        CategoriesDialog(
            state = data.state,
            categories = data.categories,
            onAddClick = {},
            onRemove = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CategoryRowPreview(
    @PreviewParameter(CategoryRowPreviewParameterProvider::class) data: CategoryRowPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        CategoryRow(
            category = data.category,
            isRemoving = data.isRemoving,
            removeEnabled = data.removeEnabled,
            onRemove = {},
        )
    }
}

// endregion
