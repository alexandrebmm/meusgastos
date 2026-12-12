package com.bruthi.aleworld.meusgastos.feature.details.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.color.colors
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.CategoryTrend
import com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider.CategoryTrendPreviewParameterProvider
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth

/**
 * Gráfico de linhas do gasto mensal da Área, na cor da Área. Um mês sem dados no celular
 * interrompe a linha; o mês atual (ainda em andamento) aparece como um círculo vazado; o
 * limite do orçamento, se houver, é uma linha tracejada. Com [hideAmounts], os valores do
 * eixo ficam ocultos (a forma da linha continua visível).
 */
@Composable
fun CategoryTrendChart(
    trend: CategoryTrend,
    hideAmounts: Boolean,
    modifier: Modifier = Modifier,
    currentMonth: YearMonth = YearMonth.now(),
) {
    val lineColor = trend.category.colors().container
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val budgetColor = MaterialTheme.colorScheme.error
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val textMeasurer = rememberTextMeasurer()
    val top = remember(trend) { chartTop(trend) }
    val bottom = remember(trend) { trend.months.mapNotNull { it.amount }.minOrNull()?.min(BigDecimal.ZERO) ?: BigDecimal.ZERO }
    val monthLabels = stringArrayResource(R.array.month_names_short)
    val noData = stringResource(R.string.trend_no_data)
    val context = LocalContext.current
    val pointsDescription = trend.months.joinToString { point ->
        context.getString(
            R.string.trend_chart_point,
            monthLabels[point.month.monthValue - 1],
            point.amount?.toPlainString() ?: noData,
        )
    }
    val description = stringResource(R.string.trend_chart_description, trend.category.name, pointsDescription)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .semantics { contentDescription = description },
    ) {
        val axisLabelHeight = 20.dp.toPx()
        val valueLabelWidth = if (hideAmounts) 0f else 56.dp.toPx()
        val left = valueLabelWidth
        val right = size.width - 8.dp.toPx()
        val chartTopPx = 8.dp.toPx()
        val chartBottomPx = size.height - axisLabelHeight
        val range = (top - bottom).toFloat().takeIf { it > 0f } ?: 1f
        fun y(amount: BigDecimal): Float =
            chartBottomPx - ((amount - bottom).toFloat() / range) * (chartBottomPx - chartTopPx)
        val step = if (trend.months.size > 1) (right - left) / (trend.months.size - 1) else 0f
        fun x(index: Int): Float = if (trend.months.size > 1) left + index * step else (left + right) / 2

        // Linhas de grade: zero (ou o mínimo), metade e topo.
        listOf(bottom, (top + bottom).divide(BigDecimal(2), 2, RoundingMode.HALF_UP), top).forEach { value ->
            val gy = y(value)
            drawLine(gridColor, Offset(left, gy), Offset(right, gy), strokeWidth = 1.dp.toPx())
            if (!hideAmounts) drawAxisLabel(textMeasurer, value.setScale(0, RoundingMode.HALF_UP).toEuroLabel(), labelStyle, gy)
        }

        trend.monthlyLimit?.let { limit ->
            val ly = y(limit)
            drawLine(
                color = budgetColor,
                start = Offset(left, ly),
                end = Offset(right, ly),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
            )
        }

        // Segmentos só entre meses vizinhos que têm dados.
        trend.months.zipWithNext().forEachIndexed { index, (a, b) ->
            if (a.amount != null && b.amount != null) {
                drawLine(
                    color = lineColor,
                    start = Offset(x(index), y(a.amount)),
                    end = Offset(x(index + 1), y(b.amount)),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        val labelEvery = if (trend.months.size > 8) 2 else 1
        trend.months.forEachIndexed { index, point ->
            val px = x(index)
            point.amount?.let { amount ->
                val center = Offset(px, y(amount))
                if (point.month == currentMonth) {
                    drawCircle(surfaceColor, radius = 5.dp.toPx(), center = center)
                    drawCircle(lineColor, radius = 5.dp.toPx(), center = center, style = Stroke(2.dp.toPx()))
                } else {
                    drawCircle(lineColor, radius = 4.5.dp.toPx(), center = center)
                }
            }
            if ((trend.months.lastIndex - index) % labelEvery == 0) {
                val layout = textMeasurer.measure(monthLabels[point.month.monthValue - 1], labelStyle)
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(
                        (px - layout.size.width / 2f).coerceIn(0f, size.width - layout.size.width),
                        size.height - layout.size.height,
                    ),
                )
            }
        }
    }
}

/** Valor do eixo à esquerda, centrado verticalmente em [y]. */
private fun DrawScope.drawAxisLabel(textMeasurer: TextMeasurer, text: String, style: TextStyle, y: Float) {
    val layout = textMeasurer.measure(text, style)
    drawText(
        textLayoutResult = layout,
        topLeft = Offset(0f, (y - layout.size.height / 2f).coerceIn(0f, size.height - layout.size.height)),
    )
}

/** Topo do eixo: o maior entre o maior gasto e o limite, com 10% de folga (mínimo 1). */
private fun chartTop(trend: CategoryTrend): BigDecimal {
    val max = listOfNotNull(trend.maxAmount, trend.monthlyLimit).maxOrNull() ?: BigDecimal.ZERO
    return if (max.signum() <= 0) BigDecimal.ONE else max.multiply(BigDecimal("1.1"))
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun CategoryTrendChartPreview(
    @PreviewParameter(CategoryTrendPreviewParameterProvider::class) trend: CategoryTrend,
) {
    MeusGastosTheme(dynamicColor = false) {
        CategoryTrendChart(trend = trend, hideAmounts = false, currentMonth = YearMonth.of(2026, 12))
    }
}

// endregion
