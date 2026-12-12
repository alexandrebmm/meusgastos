package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.model.BudgetLevel
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.BudgetProgressRowPreviewData
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.BudgetProgressRowPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme

/**
 * Orçamento de uma Área no mês: a etiqueta da Área, "€ 344,00 de € 400,00", a % e uma
 * barra de progresso que fica laranja a partir de 80% e vermelha ao passar do limite,
 * com uma linha dizendo quanto falta ou quanto passou. Com [hideAmounts], os valores
 * aparecem como "€ •,••" (a % continua).
 */
@Composable
fun BudgetProgressRow(
    progress: BudgetProgress,
    hideAmounts: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = progress.level.color()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.weight(1f)) { CategoryTag(category = progress.category) }
            Text(
                text = stringResource(
                    R.string.budget_spent_of_limit,
                    progress.spent.toEuroLabel(hideAmounts),
                    progress.monthlyLimit.toEuroLabel(hideAmounts),
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.percent_value, progress.percent.toString()),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (progress.level == BudgetLevel.OK) MaterialTheme.colorScheme.onSurfaceVariant else color,
            )
        }
        LinearProgressIndicator(
            progress = { progress.fraction },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
        )
        Text(
            text = when (progress.level) {
                BudgetLevel.EXCEEDED -> stringResource(
                    R.string.budget_exceeded_by,
                    progress.remaining.negate().toEuroLabel(hideAmounts),
                )
                else -> stringResource(R.string.budget_remaining, progress.remaining.toEuroLabel(hideAmounts))
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (progress.level == BudgetLevel.OK) MaterialTheme.colorScheme.onSurfaceVariant else color,
        )
    }
}

/** Cor da barra: a do tema abaixo de 80%, laranja de 80% a 100% e vermelha acima. */
@Composable
fun BudgetLevel.color(): Color = when (this) {
    BudgetLevel.OK -> MaterialTheme.colorScheme.primary
    BudgetLevel.WARNING -> BudgetWarningColor
    BudgetLevel.EXCEEDED -> MaterialTheme.colorScheme.error
}

/** Laranja de "perto do limite", legível no tema claro e no escuro. */
private val BudgetWarningColor = Color(0xFFE08A00)

// region Preview

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun BudgetProgressRowPreview(
    @PreviewParameter(BudgetProgressRowPreviewParameterProvider::class) data: BudgetProgressRowPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        BudgetProgressRow(progress = data.progress, hideAmounts = data.hideAmounts)
    }
}

// endregion
