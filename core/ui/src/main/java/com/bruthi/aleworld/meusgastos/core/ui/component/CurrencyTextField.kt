package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

/**
 * Campo de valor monetário: aceita apenas dígitos e uma única vírgula
 * decimal (padrão pt-BR), com o símbolo "€" fixo como prefixo. Se o
 * teclado só oferecer ponto, ele é convertido em vírgula. O parsing para
 * [java.math.BigDecimal] acontece no ViewModel.
 *
 * [imeAction] define o botão de ação do teclado e [onImeAction] o que acontece ao tocá-lo.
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
        prefix = { Text("€ ") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = imeAction),
        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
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
