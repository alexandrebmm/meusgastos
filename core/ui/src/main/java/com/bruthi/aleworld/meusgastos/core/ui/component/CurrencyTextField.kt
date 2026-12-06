package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.sp
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.CurrencyTextFieldPreviewData
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.CurrencyTextFieldPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme

private const val MAX_INTEGER_DIGITS = 4
private const val MAX_DECIMAL_DIGITS = 2

/**
 * Campo de valor monetário: aceita apenas dígitos e uma única vírgula
 * decimal (padrão pt-BR), com o símbolo "€" fixo como prefixo. Se o
 * teclado só oferecer ponto, ele é convertido em vírgula. O parsing para
 * [java.math.BigDecimal] acontece no ViewModel.
 *
 * [imeAction] define o botão de ação do teclado e [onImeAction] o que acontece ao tocá-lo.
 *
 * O valor (e o símbolo "€") usa fonte de 24.sp para ficar em destaque no formulário.
 */
@Composable
fun CurrencyTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: String? = null,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: () -> Unit = {},
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onValueChange(sanitizeAmountInput(input)) },
        label = { Text(label) },
        prefix = { Text("€ ", fontSize = AmountFontSize) },
        textStyle = LocalTextStyle.current.copy(fontSize = AmountFontSize),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = imeAction),
        visualTransformation = ThousandsSeparatorVisualTransformation,
        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        modifier = modifier.fillMaxWidth(),
    )
}

private val AmountFontSize = 36.sp

private fun sanitizeAmountInput(input: String): String {
    val commaIndex = input.indexOf(',')
    if (commaIndex < 0) {
        return input.filter { it.isDigit() }.take(MAX_INTEGER_DIGITS)
    }
    val integerPart = input.substring(0, commaIndex).filter { it.isDigit() }.take(MAX_INTEGER_DIGITS)
    val decimalPart = input.substring(commaIndex + 1).filter { it.isDigit() }.take(MAX_DECIMAL_DIGITS)
    return "$integerPart,$decimalPart"
}

/**
 * Insere o separador de milhar ("X.XXX,XX") só para exibição, quando a parte inteira do
 * valor cru atinge [MAX_INTEGER_DIGITS] dígitos. Como esse é o teto de dígitos permitido,
 * nunca há mais de um separador para inserir - simplifica bastante o mapeamento de cursor.
 */
private object ThousandsSeparatorVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val commaIndex = raw.indexOf(',')
        val integerPart = if (commaIndex >= 0) raw.substring(0, commaIndex) else raw
        val hasThousandsDot = integerPart.length == MAX_INTEGER_DIGITS

        if (!hasThousandsDot) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val rest = if (commaIndex >= 0) raw.substring(commaIndex) else ""
        val transformed = integerPart.substring(0, 1) + "." + integerPart.substring(1) + rest

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                if (offset <= 1) offset else offset + 1

            override fun transformedToOriginal(offset: Int): Int =
                if (offset <= 1) offset else offset - 1
        }

        return TransformedText(AnnotatedString(transformed), offsetMapping)
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun CurrencyTextFieldPreview(
    @PreviewParameter(CurrencyTextFieldPreviewParameterProvider::class) data: CurrencyTextFieldPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        CurrencyTextField(
            label = "Valor",
            value = data.value,
            onValueChange = {},
            isError = data.supportingText != null,
            supportingText = data.supportingText,
        )
    }
}

// endregion
