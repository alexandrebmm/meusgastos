package com.bruthi.aleworld.meusgastos.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

private const val MAX_INTEGER_DIGITS = 4
private const val MAX_DECIMAL_DIGITS = 2

/**
 * Campo de valor monetário: aceita apenas dígitos e uma única vírgula decimal (padrão
 * pt-PT), no máximo [MAX_INTEGER_DIGITS] dígitos antes da vírgula e [MAX_DECIMAL_DIGITS]
 * depois. [value] guarda o texto "cru" (ex. "1234,5", sem separador de milhar) - a
 * exibição com máscara (ex. "1.234,5") é só visual, via [ThousandsSeparatorVisualTransformation].
 * O parsing para [java.math.BigDecimal] acontece no ViewModel a partir do valor cru.
 */
@Composable
fun CurrencyTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onValueChange(sanitizeAmountInput(input)) },
        label = { Text(label) },
        prefix = { Text("€ ") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        visualTransformation = ThousandsSeparatorVisualTransformation,
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        modifier = modifier.fillMaxWidth(),
    )
}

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
