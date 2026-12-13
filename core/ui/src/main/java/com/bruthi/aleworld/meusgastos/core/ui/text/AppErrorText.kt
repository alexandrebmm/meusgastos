package com.bruthi.aleworld.meusgastos.core.ui.text

import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.ui.R

/** Mensagem do erro para o usuário. */
fun AppError.toUiText(): UiText = when (this) {
    AppError.MissingAppsScriptUrl -> uiText(R.string.error_missing_apps_script_url)
    AppError.MissingPassword -> uiText(R.string.error_missing_password)
    AppError.WrongPassword -> uiText(R.string.error_wrong_password)
    AppError.WrongPasswordUpdateInSettings -> uiText(R.string.error_wrong_password_update_in_settings)
    AppError.MonthSheetNotFound -> uiText(R.string.error_month_sheet_not_found)
    is AppError.SheetRejected -> uiText(
        R.string.error_sheet_rejected,
        detail?.toUiText() ?: uiText(R.string.error_sheet_rejected_unknown),
    )
    AppError.HtmlResponse -> uiText(R.string.error_html_response)
    AppError.NoConnection -> uiText(R.string.error_no_connection)
    AppError.Unexpected -> uiText(R.string.error_unexpected)
    AppError.ExpenseNotFound -> uiText(R.string.error_expense_not_found)
    AppError.DateMustStayInMonth -> uiText(R.string.error_date_must_stay_in_month)
    AppError.MissingSheetRowId -> uiText(R.string.error_missing_sheet_row_id)
    AppError.EmptyCategoryName -> uiText(R.string.error_empty_category_name)
    AppError.CategoryAlreadyExists -> uiText(R.string.error_category_already_exists)
    AppError.LastCategory -> uiText(R.string.error_last_category)
    AppError.EmptyPaymentMethodName -> uiText(R.string.error_empty_payment_method_name)
    AppError.PaymentMethodAlreadyExists -> uiText(R.string.error_payment_method_already_exists)
    AppError.LastPaymentMethod -> uiText(R.string.error_last_payment_method)
    AppError.ReimbursementRowNotFound -> uiText(R.string.error_reimbursement_row_not_found)
    is AppError.PaymentMethodsInUse -> uiText(
        R.string.error_payment_methods_in_use,
        names.map { it.toUiText() }.joinWithAnd(),
    )
    AppError.MonthClosed -> uiText(R.string.error_month_closed)
    AppError.MonthNotPast -> uiText(R.string.error_month_not_past)
    AppError.MonthNotSynced -> uiText(R.string.error_month_not_synced)
    AppError.PendingReimbursementsInMonth -> uiText(R.string.error_pending_reimbursements_in_month)
}
