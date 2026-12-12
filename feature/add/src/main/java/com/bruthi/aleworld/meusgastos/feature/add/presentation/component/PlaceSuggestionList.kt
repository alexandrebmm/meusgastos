package com.bruthi.aleworld.meusgastos.feature.add.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.component.CategoryTag
import com.bruthi.aleworld.meusgastos.core.ui.component.PaymentMethodTag
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider.PlaceSuggestionListPreviewParameterProvider

/**
 * Locais já usados, logo abaixo do campo Local. Cada linha mostra o Local e, como
 * etiquetas coloridas, a Área e a Forma que são preenchidas junto ao escolhê-lo.
 */
@Composable
internal fun PlaceSuggestionList(
    suggestions: List<PlaceSuggestion>,
    onSelected: (PlaceSuggestion) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            suggestions.forEachIndexed { index, suggestion ->
                if (index > 0) HorizontalDivider()
                PlaceSuggestionRow(suggestion = suggestion, onClick = { onSelected(suggestion) })
            }
        }
    }
}

/** Uma sugestão: o Local à esquerda e as etiquetas de Área e Forma à direita. */
@Composable
private fun PlaceSuggestionRow(
    suggestion: PlaceSuggestion,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = suggestion.place,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        suggestion.category?.let { CategoryTag(category = it) }
        suggestion.paymentMethod?.let { PaymentMethodTag(paymentMethod = it) }
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun PlaceSuggestionListPreview(
    @PreviewParameter(PlaceSuggestionListPreviewParameterProvider::class) suggestions: List<PlaceSuggestion>,
) {
    MeusGastosTheme(dynamicColor = false) {
        PlaceSuggestionList(suggestions = suggestions, onSelected = {})
    }
}

// endregion
