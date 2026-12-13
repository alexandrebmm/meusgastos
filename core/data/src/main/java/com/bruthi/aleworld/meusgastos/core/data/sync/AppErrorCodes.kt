package com.bruthi.aleworld.meusgastos.core.data.sync

import com.bruthi.aleworld.meusgastos.core.model.AppError

/**
 * Código de um [AppError] para guardar nos dados de saída do WorkManager (que só aceita
 * tipos simples, e é como a fila de envio guarda o motivo de uma recusa).
 * [AppError.SheetRejected] e [AppError.PaymentMethodsInUse] levam os dados depois de ":".
 */
internal fun AppError.toCode(): String = when (this) {
    is AppError.SheetRejected -> "$SHEET_REJECTED:${detail.orEmpty()}"
    is AppError.PaymentMethodsInUse -> "$PAYMENT_METHODS_IN_USE:${names.joinToString(NAME_SEPARATOR)}"
    else -> this::class.simpleName.orEmpty()
}

/** Volta de [toCode]; código ausente ou desconhecido vira [AppError.Unexpected]. */
internal fun appErrorFromCode(code: String?): AppError {
    if (code == null) return AppError.Unexpected
    if (code.startsWith("$SHEET_REJECTED:")) {
        return AppError.SheetRejected(code.substringAfter(':').ifEmpty { null })
    }
    if (code.startsWith("$PAYMENT_METHODS_IN_USE:")) {
        return AppError.PaymentMethodsInUse(
            code.substringAfter(':').split(NAME_SEPARATOR).filter { it.isNotEmpty() },
        )
    }
    return SimpleErrors.firstOrNull { it::class.simpleName == code } ?: AppError.Unexpected
}

private const val SHEET_REJECTED = "SheetRejected"
private const val PAYMENT_METHODS_IN_USE = "PaymentMethodsInUse"

/** Separa os nomes (caractere que não aparece num nome digitado). */
private const val NAME_SEPARATOR = "\u001F"

/** Os [AppError] sem dados (os `data object`), para achar pelo nome. */
private val SimpleErrors: List<AppError> = listOf(
    AppError.MissingAppsScriptUrl,
    AppError.MissingPassword,
    AppError.WrongPassword,
    AppError.WrongPasswordUpdateInSettings,
    AppError.MonthSheetNotFound,
    AppError.HtmlResponse,
    AppError.NoConnection,
    AppError.Unexpected,
    AppError.ExpenseNotFound,
    AppError.DateMustStayInMonth,
    AppError.MissingSheetRowId,
    AppError.EmptyCategoryName,
    AppError.CategoryAlreadyExists,
    AppError.LastCategory,
    AppError.EmptyPaymentMethodName,
    AppError.PaymentMethodAlreadyExists,
    AppError.LastPaymentMethod,
    AppError.ReimbursementRowNotFound,
    AppError.MonthClosed,
    AppError.MonthNotPast,
    AppError.MonthNotSynced,
    AppError.PendingReimbursementsInMonth,
)
