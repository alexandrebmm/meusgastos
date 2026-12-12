package com.bruthi.aleworld.meusgastos.feature.list.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.color.colors
import com.bruthi.aleworld.meusgastos.core.ui.component.CategoryTag
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTag
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTagDefaults
import com.bruthi.aleworld.meusgastos.core.ui.component.CurrencyTextField
import com.bruthi.aleworld.meusgastos.core.ui.component.ImeAwareAlertDialog
import com.bruthi.aleworld.meusgastos.core.ui.component.LabeledRadioGroup
import com.bruthi.aleworld.meusgastos.core.ui.component.PaymentMethodTag
import com.bruthi.aleworld.meusgastos.core.ui.format.toAmountLabel
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.isPendingReimbursement
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.AmountActionPreviewData
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.AmountActionPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.DetailLinePreviewData
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.DetailLinePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.ExpenseDetailStatePreviewParameterProvider
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Popup com todas as informações de um gasto. Forma e Área aparecem como etiquetas com as
 * cores da planilha ([PaymentMethodTag]/[CategoryTag]), como no resto do app.
 *
 * - Gasto comum: "Fechar" e "Editar" (abre a tela "Editar despesa", via [onEdit]). Com
 *   [hideAmounts], o Valor aparece como "€ •,••".
 * - Ressarcimento sem valor: no lugar de Valor e Forma, os mesmos campos da tela de
 *   adicionar (o Valor sugere, em cinza, metade do gasto anterior; o ✓ no fim do campo
 *   aceita a sugestão e, com o Valor preenchido, vira um ✕ que o apaga); "Cancelar" fecha e
 *   "Ressarcido" (ativo só com Valor e Forma preenchidos) grava na planilha e no celular,
 *   com a data de hoje. As opções de Forma são as de [paymentMethods] marcadas como
 *   "Aceita ressarcimento" nas Configurações.
 */
@Composable
internal fun ExpenseDetailDialog(
    state: ExpenseDetailState,
    paymentMethods: List<PaymentMethod>,
    hideAmounts: Boolean,
    onAmountChange: (String) -> Unit,
    onPaymentMethodChange: (PaymentMethod) -> Unit,
    onDismiss: () -> Unit,
    onSettle: () -> Unit,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null,
) {
    val expense = state.expense
    val pending = state.isPendingReimbursement

    // Botão no fim do campo Valor: ✓ para aceitar a sugestão ou ✕ para apagar o valor.
    val showAmountAction = state.amountText.isNotEmpty() || state.suggestedAmount != null
    val amountAction: @Composable () -> Unit = {
        AmountActionButton(
            amountText = state.amountText,
            suggestedAmount = state.suggestedAmount,
            onAmountChange = onAmountChange,
        )
    }

    // Popup que fica acima do teclado (o AlertDialog padrão ficava escondido atrás dele).
    ImeAwareAlertDialog(
        onDismissRequest = { if (!state.isSaving) onDismiss() },
        title = {
            Text(stringResource(if (pending) R.string.expense_detail_reimbursement else R.string.expense_detail_title))
        },
        text = {
            // Lidos aqui dentro de propósito: o popup é outra janela, e o foco/teclado que
            // valem para o campo são os dela (os de fora são os da tela de listagem).
            val focusManager = LocalFocusManager.current
            val keyboardController = LocalSoftwareKeyboardController.current
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                DetailLine(label = stringResource(R.string.label_date), value = expense.date.toFullDateLabel())
                if (!pending) {
                    DetailLine(
                        label = stringResource(R.string.label_amount),
                        value = expense.amount?.toEuroLabel(hidden = hideAmounts).orEmpty(),
                    )
                    DetailLine(label = stringResource(R.string.label_payment_method)) {
                        val method = expense.paymentMethod
                        if (method != null) {
                            PaymentMethodTag(
                                paymentMethod = method,
                                textStyle = MaterialTheme.typography.bodyLarge,
                                contentPadding = ColorTagDefaults.LargePadding,
                            )
                        } else {
                            DetailValueText(value = "")
                        }
                    }
                }
                DetailLine(label = stringResource(R.string.label_category)) {
                    CategoryTag(
                        category = expense.category,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        contentPadding = ColorTagDefaults.LargePadding,
                    )
                }
                DetailLine(label = stringResource(R.string.label_place), value = expense.place)
                DetailLine(label = stringResource(R.string.label_description), value = expense.description)

                if (pending) {
                    CurrencyTextField(
                        label = stringResource(R.string.label_amount),
                        value = state.amountText,
                        onValueChange = onAmountChange,
                        imeAction = ImeAction.Done,
                        // "Confirmar" do teclado só fecha o teclado (e tira o foco do campo).
                        onImeAction = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        },
                        placeholder = state.suggestedAmount?.toAmountLabel(),
                        supportingText = stringResource(R.string.expense_detail_date_becomes_today),
                        trailingIcon = if (showAmountAction) amountAction else null,
                    )
                    // O grupo assume as cores da forma escolhida (as mesmas da planilha).
                    val paymentMethodColors = state.paymentMethod?.colors()
                    // Só as Formas marcadas como "Aceita ressarcimento" nas Configurações.
                    LabeledRadioGroup(
                        label = stringResource(R.string.label_payment_method),
                        options = paymentMethods.filter { it.acceptsReimbursement },
                        selected = state.paymentMethod,
                        optionLabel = PaymentMethod::label,
                        onSelected = onPaymentMethodChange,
                        containerColor = paymentMethodColors?.container ?: Color.Unspecified,
                        contentColor = paymentMethodColors?.content ?: Color.Unspecified,
                    )
                }

                state.errorMessage?.let { message ->
                    Text(
                        text = message.asString(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            if (pending) {
                TextButton(onClick = onSettle, enabled = state.canSettle) {
                    Text(
                        stringResource(
                            if (state.isSaving) R.string.expense_detail_saving else R.string.expense_detail_reimbursed,
                        ),
                    )
                }
            } else {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
            }
        },
        dismissButton = when {
            pending -> {
                { TextButton(onClick = onDismiss, enabled = !state.isSaving) { Text(stringResource(R.string.action_cancel)) } }
            }
            onEdit != null -> {
                { TextButton(onClick = onEdit) { Text(stringResource(R.string.action_edit)) } }
            }
            else -> null
        },
        modifier = modifier,
    )
}

/** Rótulo pequeno em cima e o valor em texto embaixo; valor vazio vira "—". */
@Composable
internal fun DetailLine(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    DetailLine(label = label, modifier = modifier) { DetailValueText(value = value) }
}

/**
 * Rótulo pequeno em cima e um conteúdo qualquer embaixo (ex.: a etiqueta colorida da Forma
 * ou da Área, com as mesmas cores usadas no resto do app).
 */
@Composable
internal fun DetailLine(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}

/** Valor de uma linha de detalhe em texto; vazio vira "—". */
@Composable
internal fun DetailValueText(
    value: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = value.ifBlank { "—" },
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier,
    )
}

/**
 * Botão no fim do campo Valor:
 * - campo preenchido: ✕ (tom mais suave) que apaga o Valor;
 * - campo vazio e com sugestão: ✓ (cor de destaque) que preenche o Valor com a sugestão;
 * - vazio e sem sugestão: nada.
 */
@Composable
internal fun AmountActionButton(
    amountText: String,
    suggestedAmount: BigDecimal?,
    onAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val buttonModifier = modifier
        .padding(end = 8.dp)
        .size(AMOUNT_ACTION_SIZE)
    when {
        amountText.isNotEmpty() -> FilledTonalIconButton(
            onClick = { onAmountChange("") },
            modifier = buttonModifier,
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.expense_detail_clear_amount),
                modifier = Modifier.size(AMOUNT_ACTION_ICON_SIZE),
            )
        }
        suggestedAmount != null -> FilledIconButton(
            onClick = { onAmountChange(suggestedAmount.toAmountInput()) },
            modifier = buttonModifier,
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = stringResource(R.string.expense_detail_use_suggested_amount),
                modifier = Modifier.size(AMOUNT_ACTION_ICON_SIZE),
            )
        }
    }
}

private val AMOUNT_ACTION_SIZE = 48.dp
private val AMOUNT_ACTION_ICON_SIZE = 32.dp

/** Valor no formato do campo: vírgula decimal, sem separador de milhar ("1234,56"). */
private fun BigDecimal.toAmountInput(): String =
    setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',')

// region Preview

@Preview(showBackground = true)
@Composable
private fun ExpenseDetailDialogPreview(
    @PreviewParameter(ExpenseDetailStatePreviewParameterProvider::class) state: ExpenseDetailState,
) {
    MeusGastosTheme(dynamicColor = false) {
        ExpenseDetailDialog(
            state = state,
            paymentMethods = DefaultPaymentMethods.all,
            hideAmounts = false,
            onAmountChange = {},
            onPaymentMethodChange = {},
            onDismiss = {},
            onSettle = {},
            onEdit = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailLinePreview(
    @PreviewParameter(DetailLinePreviewParameterProvider::class) data: DetailLinePreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        val colors = data.colors
        if (colors != null) {
            DetailLine(label = data.label) {
                ColorTag(
                    label = data.value,
                    colors = colors,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    contentPadding = ColorTagDefaults.LargePadding,
                )
            }
        } else {
            DetailLine(label = data.label, value = data.value)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailValueTextPreview(
    @PreviewParameter(DetailLinePreviewParameterProvider::class) data: DetailLinePreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        DetailValueText(value = data.value)
    }
}

@Preview(showBackground = true)
@Composable
private fun AmountActionButtonPreview(
    @PreviewParameter(AmountActionPreviewParameterProvider::class) data: AmountActionPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        AmountActionButton(
            amountText = data.amountText,
            suggestedAmount = data.suggestedAmount,
            onAmountChange = {},
        )
    }
}

// endregion
