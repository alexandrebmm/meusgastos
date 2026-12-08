package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors
import com.bruthi.aleworld.meusgastos.core.ui.color.colors
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.ColorTagPreviewData
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.ColorTagPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme

/**
 * Etiqueta com fundo e letra nas cores de uma Forma ou Área (as mesmas da planilha).
 *
 * Toda tela que mostrar uma Forma ou uma Área deve usar [PaymentMethodTag] / [CategoryTag]
 * (ou esta etiqueta), nunca o rótulo em texto simples, para o visual ser o mesmo em todo
 * o app. [textStyle] e [contentPadding] permitem uma etiqueta maior (ex.: popup de detalhes)
 * ou menor (ex.: linha da listagem).
 */
@Composable
fun ColorTag(
    label: String,
    colors: FieldColors,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.labelMedium,
    contentPadding: PaddingValues = ColorTagDefaults.SmallPadding,
) {
    Surface(
        color = colors.container,
        contentColor = colors.content,
        shape = RoundedCornerShape(4.dp),
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = textStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(contentPadding),
        )
    }
}

/** Etiqueta da Forma, com as cores dela. */
@Composable
fun PaymentMethodTag(
    paymentMethod: PaymentMethod,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.labelMedium,
    contentPadding: PaddingValues = ColorTagDefaults.SmallPadding,
) {
    ColorTag(
        label = paymentMethod.label,
        colors = paymentMethod.colors(),
        modifier = modifier,
        textStyle = textStyle,
        contentPadding = contentPadding,
    )
}

/** Etiqueta da Área, com as cores dela. */
@Composable
fun CategoryTag(
    category: ExpenseCategory,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.labelMedium,
    contentPadding: PaddingValues = ColorTagDefaults.SmallPadding,
) {
    ColorTag(
        label = category.label,
        colors = category.colors(),
        modifier = modifier,
        textStyle = textStyle,
        contentPadding = contentPadding,
    )
}

/** Espaçamentos internos da etiqueta: pequeno (listas) e grande (detalhes). */
object ColorTagDefaults {
    val SmallPadding = PaddingValues(horizontal = 6.dp, vertical = 1.dp)
    val LargePadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun ColorTagPreview(
    @PreviewParameter(ColorTagPreviewParameterProvider::class) data: ColorTagPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        if (data.large) {
            ColorTag(
                label = data.label,
                colors = data.colors,
                textStyle = MaterialTheme.typography.bodyLarge,
                contentPadding = ColorTagDefaults.LargePadding,
            )
        } else {
            ColorTag(label = data.label, colors = data.colors)
        }
    }
}

// endregion
