package com.bruthi.aleworld.meusgastos.core.data.sync

import com.bruthi.aleworld.meusgastos.core.model.AppError

/**
 * Código de um [AppError] para guardar nos dados de saída do WorkManager (que só aceita
 * tipos simples). [AppError.SheetRejected] leva o motivo depois de ":".
 */
internal fun AppError.toCode(): String = when (this) {
    is AppError.SheetRejected -> "$SHEET_REJECTED:${detail.orEmpty()}"
    else -> this::class.simpleName.orEmpty()
}

/** Volta de [toCode]; código ausente ou desconhecido vira [AppError.Unexpected]. */
internal fun appErrorFromCode(code: String?): AppError {
    if (code == null) return AppError.Unexpected
    if (code.startsWith("$SHEET_REJECTED:")) {
        return AppError.SheetRejected(code.substringAfter(':').ifEmpty { null })
    }
    return SimpleErrors.firstOrNull { it::class.simpleName == code } ?: AppError.Unexpected
}

private const val SHEET_REJECTED = "SheetRejected"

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
)
