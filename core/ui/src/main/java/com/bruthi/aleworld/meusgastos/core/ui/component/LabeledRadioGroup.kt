package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.LabeledRadioGroupPreviewData
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.LabeledRadioGroupPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme

private val GroupCornerRadius = 8.dp
private val ItemCornerRadius = 8.dp

/**
 * Grupo de RadioButtons: só uma opção pode estar selecionada por vez.
 * As opções quebram linha automaticamente quando não cabem na largura da tela.
 *
 * [containerColor] pinta o fundo do grupo e [contentColor] é usada no texto, nos
 * RadioButtons e no contorno tracejado em volta da opção selecionada. A opção selecionada
 * fica sempre em negrito. Sem essas cores
 * (o padrão), o grupo mantém o visual normal do tema, sem contorno.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> LabeledRadioGroup(
    label: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: String? = null,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
) {
    val hasCustomColors = containerColor.isSpecified && contentColor.isSpecified
    val labelColor = when {
        isError -> MaterialTheme.colorScheme.error
        hasCustomColors -> contentColor
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val textColor = if (hasCustomColors) contentColor else Color.Unspecified
    val radioColors = if (hasCustomColors) {
        RadioButtonDefaults.colors(selectedColor = contentColor, unselectedColor = contentColor)
    } else {
        RadioButtonDefaults.colors()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(GroupCornerRadius))
            .then(if (hasCustomColors) Modifier.background(containerColor) else Modifier)
            .padding(vertical = 4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = labelColor,
            modifier = Modifier.padding(start = 4.dp),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        // Contorno tracejado só na opção escolhida, na cor do texto.
                        .then(
                            if (isSelected && hasCustomColors) {
                                Modifier.dashedBorder(color = contentColor, cornerRadius = ItemCornerRadius)
                            } else {
                                Modifier
                            },
                        )
                        .clip(RoundedCornerShape(ItemCornerRadius))
                        // A linha inteira (botão + texto) é clicável.
                        .selectable(
                            selected = isSelected,
                            onClick = { onSelected(option) },
                            role = Role.RadioButton,
                        )
                        .padding(end = 12.dp),
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = null,
                        colors = radioColors,
                        modifier = Modifier.padding(12.dp),
                    )
                    Text(
                        text = optionLabel(option),
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor,
                        // Só a opção escolhida fica em negrito.
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
        if (supportingText != null) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = labelColor,
                modifier = Modifier.padding(start = 16.dp),
            )
        }
    }
}

/** Contorno tracejado (traço de 6 dp, espaço de 4 dp) com cantos arredondados. */
private fun Modifier.dashedBorder(color: Color, cornerRadius: Dp): Modifier = drawBehind {
    val strokeWidth = 1.5.dp.toPx()
    val inset = strokeWidth / 2
    drawRoundRect(
        color = color,
        topLeft = Offset(inset, inset),
        size = Size(size.width - strokeWidth, size.height - strokeWidth),
        cornerRadius = CornerRadius(cornerRadius.toPx()),
        style = Stroke(
            width = strokeWidth,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
        ),
    )
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun LabeledRadioGroupPreview(
    @PreviewParameter(LabeledRadioGroupPreviewParameterProvider::class) data: LabeledRadioGroupPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        LabeledRadioGroup(
            label = stringResource(R.string.label_payment_method),
            options = data.options,
            selected = data.selected,
            optionLabel = { it },
            onSelected = {},
            isError = data.supportingText != null,
            supportingText = data.supportingText,
            containerColor = data.containerColor,
            contentColor = data.contentColor,
        )
    }
}

// endregion
