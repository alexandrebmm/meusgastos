package com.bruthi.aleworld.meusgastos.feature.add.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider.ColoredChipGroupPreviewData
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider.ColoredChipGroupPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider.ColoredChipPreviewData
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider.ColoredChipPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider.ExpandChipPreviewParameterProvider

/**
 * Escolha única entre etiquetas coloridas (Formas ou Áreas), todas visíveis de uma vez:
 * um toque escolhe, sem abrir menu. Cada opção tem as cores da planilha; a escolhida ganha
 * o contorno e o ✓, e as outras ficam mais apagadas.
 *
 * Com [collapsedOptions], o grupo começa só com elas (e com a escolhida, se for outra) e
 * um botão "Ver mais (n)" no fim; tocado, mostra todas as [options] ([expanded]) e vira
 * "Ver menos".
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> ColoredChipGroup(
    label: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    optionColors: @Composable (T) -> FieldColors,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    errorText: String? = null,
    collapsedOptions: List<T>? = null,
    expanded: Boolean = true,
    onExpandedChange: (Boolean) -> Unit = {},
) {
    // Só recolhe se sobrar alguma opção de fora (senão, o botão não teria o que mostrar).
    val canCollapse = collapsedOptions != null &&
        collapsedOptions.isNotEmpty() &&
        options.any { it !in collapsedOptions }
    val visibleOptions = if (!canCollapse || expanded) {
        options
    } else {
        // A escolhida continua visível mesmo fora das recolhidas.
        collapsedOptions.orEmpty() + listOfNotNull(selected?.takeIf { it !in collapsedOptions.orEmpty() })
    }
    val hiddenCount = options.size - visibleOptions.size

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (errorText != null) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            visibleOptions.forEach { option ->
                ColoredChip(
                    label = optionLabel(option),
                    colors = optionColors(option),
                    isSelected = option == selected,
                    isDimmed = selected != null && option != selected,
                    onClick = { onSelected(option) },
                )
            }
            if (canCollapse) {
                ExpandChip(
                    expanded = expanded,
                    hiddenCount = hiddenCount,
                    onClick = { onExpandedChange(!expanded) },
                )
            }
        }
        errorText?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

/**
 * Uma opção: etiqueta com as cores da Forma ou Área. Escolhida ([isSelected]), ganha o ✓ e
 * um contorno; com outra escolhida ([isDimmed]), fica mais apagada.
 */
@Composable
internal fun ColoredChip(
    label: String,
    colors: FieldColors,
    isSelected: Boolean,
    isDimmed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = colors.container,
        contentColor = colors.content,
        border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface) else null,
        modifier = modifier
            .alpha(if (isDimmed) DIMMED_ALPHA else 1f)
            .semantics {
                role = Role.RadioButton
                selected = isSelected
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .heightIn(min = 40.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            if (isSelected) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** "Ver mais (n)" / "Ver menos": mostra ou esconde as opções além das recolhidas. */
@Composable
internal fun ExpandChip(
    expanded: Boolean,
    hiddenCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AssistChip(
        onClick = onClick,
        label = {
            Text(
                text = if (expanded) {
                    stringResource(R.string.show_less)
                } else {
                    stringResource(R.string.show_more_count, hiddenCount)
                },
                style = MaterialTheme.typography.labelLarge,
            )
        },
        trailingIcon = {
            Icon(
                imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        },
        // Mesma altura das etiquetas.
        modifier = modifier.height(40.dp),
    )
}

/** Opacidade das opções não escolhidas (com alguma escolhida). */
private const val DIMMED_ALPHA = 0.35f

// region Preview

@Preview(showBackground = true, widthDp = 400)
@Composable
private fun ColoredChipGroupPreview(
    @PreviewParameter(ColoredChipGroupPreviewParameterProvider::class) data: ColoredChipGroupPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        ColoredChipGroup(
            label = data.label,
            options = data.options,
            selected = data.selected,
            optionLabel = { it.name },
            optionColors = { it.colors },
            onSelected = {},
            errorText = data.errorText,
            collapsedOptions = data.collapsedOptions,
            expanded = data.expanded,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ColoredChipPreview(
    @PreviewParameter(ColoredChipPreviewParameterProvider::class) data: ColoredChipPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        ColoredChip(
            label = data.option.name,
            colors = data.option.colors,
            isSelected = data.isSelected,
            isDimmed = data.isDimmed,
            onClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpandChipPreview(
    @PreviewParameter(ExpandChipPreviewParameterProvider::class) expanded: Boolean,
) {
    MeusGastosTheme(dynamicColor = false) {
        ExpandChip(expanded = expanded, hiddenCount = 11, onClick = {})
    }
}

// endregion
