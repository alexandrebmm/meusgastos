package com.bruthi.aleworld.meusgastos.feature.list.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors
import com.bruthi.aleworld.meusgastos.core.ui.color.colors
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.ExpenseFilter
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.ColoredFilterChipPreviewData
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.ColoredFilterChipPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.ExpenseFilterPreviewParameterProvider

/**
 * Popup "Filtrar": "Ver ressarcimentos pendentes" e as Formas ([paymentMethods]) e Áreas
 * ([categories]) do usuário, as das Configurações, como opções marcáveis (várias de cada
 * vez). Nada marcado num campo = sem filtro naquele campo. "Limpar"
 * desmarca tudo, "Cancelar" descarta as mudanças e "Aplicar" filtra a lista.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FilterDialog(
    filter: ExpenseFilter,
    paymentMethods: List<PaymentMethod>,
    categories: List<ExpenseCategory>,
    onPaymentMethodToggle: (PaymentMethod) -> Unit,
    onCategoryToggle: (ExpenseCategory) -> Unit,
    onShowReimbursementsToggle: () -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.list_filter)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                // A linha inteira é clicável, não só a caixinha.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = filter.showReimbursements,
                            role = Role.Checkbox,
                            onValueChange = { onShowReimbursementsToggle() },
                        ),
                ) {
                    Checkbox(checked = filter.showReimbursements, onCheckedChange = null)
                    Text(stringResource(R.string.filter_pending_reimbursements), style = MaterialTheme.typography.bodyLarge)
                }
                Text(stringResource(R.string.label_payment_method), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    paymentMethods.forEach { method ->
                        ColoredFilterChip(
                            label = method.label,
                            colors = method.colors(),
                            selected = filter.isSelected(method),
                            onClick = { onPaymentMethodToggle(method) },
                        )
                    }
                }
                Text(stringResource(R.string.label_category), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { category ->
                        ColoredFilterChip(
                            label = category.label,
                            colors = category.colors(),
                            selected = filter.isSelected(category),
                            onClick = { onCategoryToggle(category) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onApply) { Text(stringResource(R.string.filter_apply)) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onClear, enabled = filter.isActive) { Text(stringResource(R.string.filter_clear)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
        modifier = modifier,
    )
}

/** Opção marcável; quando marcada, usa as cores da Forma/Área na planilha. */
@Composable
internal fun ColoredFilterChip(
    label: String,
    colors: FieldColors,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
        } else {
            null
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.container,
            selectedLabelColor = colors.content,
            selectedLeadingIconColor = colors.content,
        ),
        modifier = modifier,
    )
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun FilterDialogPreview(
    @PreviewParameter(ExpenseFilterPreviewParameterProvider::class) filter: ExpenseFilter,
) {
    MeusGastosTheme(dynamicColor = false) {
        FilterDialog(
            filter = filter,
            paymentMethods = DefaultPaymentMethods.all,
            categories = DefaultCategories.all,
            onPaymentMethodToggle = {},
            onCategoryToggle = {},
            onShowReimbursementsToggle = {},
            onClear = {},
            onDismiss = {},
            onApply = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ColoredFilterChipPreview(
    @PreviewParameter(ColoredFilterChipPreviewParameterProvider::class) data: ColoredFilterChipPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        ColoredFilterChip(
            label = data.label,
            colors = data.colors,
            selected = data.selected,
            onClick = {},
        )
    }
}

// endregion
