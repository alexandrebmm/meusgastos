package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.sp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.CurrencyTextFieldPreviewData
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.CurrencyTextFieldPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme

/** Máximo de dígitos digitados: 6 (4 inteiros + 2 decimais), ou seja, € 9.999,99. */
private const val MAX_DIGITS = 6

private val AmountFontSize = 36.sp

/**
 * Campo de valor monetário em euro, com máscara "0,00" no estilo caixa registradora:
 * cada dígito digitado entra pela direita e empurra os anteriores para a esquerda.
 * Ex.: digitando 1, 3, 5 e 3 o campo mostra 0,01 → 0,13 → 1,35 → 13,53.
 *
 * - Vazio, o campo exibe "0,00" (ou nada, com [showEmptyMask] false) e [value] é "".
 * - O apagar remove o último dígito (13,53 → 1,35).
 * - O máximo é € 9.999,99; dígitos além disso são ignorados.
 * - O cursor fica sempre no fim, para os dígitos entrarem sempre pela direita.
 *
 * [value] e o que sai em [onValueChange] usam vírgula decimal e não têm separador de
 * milhar (ex.: "1234,56"); o ponto de milhar ("1.234,56") é só de exibição. O parsing
 * para [java.math.BigDecimal] acontece no ViewModel.
 *
 * [placeholder] (ex.: "1,50") é uma sugestão exibida em cinza enquanto o campo está vazio
 * e sem foco. Não é um valor: [value] continua "" e, ao tocar no campo, a sugestão some e
 * aparece a máscara "0,00" para digitar.
 *
 * [showEmptyMask] false deixa o campo vazio sem a máscara "0,00" (ex.: tela Adicionar); o
 * primeiro dígito já aparece formatado ("0,05"). Nesse modo o "€" vai à esquerda, como
 * ícone, para ficar sempre visível: o prefixo do campo só aparece com foco ou com texto.
 *
 * [trailingIcon] é um conteúdo opcional no fim do campo (ex.: um botão).
 *
 * [imeAction] define o botão de ação do teclado e [onImeAction] o que acontece ao tocá-lo.
 * O valor (e o símbolo "€") usa fonte grande para ficar em destaque no formulário.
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
    placeholder: String? = null,
    showEmptyMask: Boolean = true,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    var isFocused by remember { mutableStateOf(false) }
    val showPlaceholder = placeholder != null && value.isEmpty() && !isFocused
    val display = if (showPlaceholder) {
        placeholder.orEmpty()
    } else if (value.isEmpty() && !showEmptyMask) {
        ""
    } else {
        formatCents(value.toCentDigits(), withThousandsSeparator = true)
    }
    val textColor = if (showPlaceholder) {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = PLACEHOLDER_ALPHA)
    } else {
        Color.Unspecified
    }

    OutlinedTextField(
        value = TextFieldValue(text = display, selection = TextRange(display.length)),
        onValueChange = { input ->
            val digits = input.text.toCentDigits().take(MAX_DIGITS)
            onValueChange(if (digits.isEmpty()) "" else formatCents(digits, withThousandsSeparator = false))
        },
        label = { Text(label) },
        prefix = if (showEmptyMask) {
            { Text("€ ", fontSize = AmountFontSize) }
        } else {
            null
        },
        leadingIcon = if (showEmptyMask) {
            null
        } else {
            { Text("€", fontSize = AmountFontSize) }
        },
        trailingIcon = trailingIcon,
        textStyle = LocalTextStyle.current.copy(fontSize = AmountFontSize, color = textColor),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused },
    )
}

private const val PLACEHOLDER_ALPHA = 0.6f

/** Só os dígitos, sem zeros à esquerda: "0,13" → "13"; "1.234,56" → "123456". */
private fun String.toCentDigits(): String = filter(Char::isDigit).trimStart('0')

/**
 * Formata dígitos como cêntimos: "" → "0,00", "1" → "0,01", "1353" → "13,53",
 * "123456" → "1.234,56" (com separador de milhar) ou "1234,56" (sem).
 */
private fun formatCents(digits: String, withThousandsSeparator: Boolean): String {
    val padded = digits.padStart(3, '0')
    val integerPart = padded.dropLast(2).trimStart('0').ifEmpty { "0" }
    val decimalPart = padded.takeLast(2)
    val formattedInteger = if (withThousandsSeparator) {
        integerPart.reversed().chunked(3).joinToString(".").reversed()
    } else {
        integerPart
    }
    return "$formattedInteger,$decimalPart"
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun CurrencyTextFieldPreview(
    @PreviewParameter(CurrencyTextFieldPreviewParameterProvider::class) data: CurrencyTextFieldPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        CurrencyTextField(
            label = stringResource(R.string.label_amount),
            value = data.value,
            onValueChange = {},
            isError = data.supportingText != null,
            supportingText = data.supportingText,
            placeholder = data.placeholder,
            showEmptyMask = data.showEmptyMask,
        )
    }
}

// endregion
