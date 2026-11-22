package com.bruthi.aleworld.meusgastos.ui.addexpense.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType

/**
 * Campo de valor monetário: aceita apenas dígitos e uma única vírgula
 * decimal (padrão pt-BR), com o símbolo "€" fixo como prefixo. Se o
 * teclado só oferecer ponto, ele é convertido em vírgula. O parsing para
 * [java.math.BigDecimal] acontece no ViewModel.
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
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        modifier = modifier.fillMaxWidth(),
    )
}

private fun sanitizeAmountInput(input: String): String {
    var seenComma = false
    return input.replace('.', ',').filter { char ->
        when {
            char.isDigit() -> true
            char == ',' && !seenComma -> {
                seenComma = true
                true
            }
            else -> false
        }
    }
}
