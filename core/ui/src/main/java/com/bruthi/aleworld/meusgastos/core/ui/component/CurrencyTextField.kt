package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.sp
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.CurrencyTextFieldPreviewData
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.CurrencyTextFieldPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme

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
        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        modifier = modifier.fillMaxWidth(),
    )
}

private val AmountFontSize = 36.sp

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
