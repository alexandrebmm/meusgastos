package com.bruthi.aleworld.meusgastos.core.data.sync

import com.bruthi.aleworld.meusgastos.core.model.AppError
import org.junit.Assert.assertEquals
import org.junit.Test

class AppErrorCodesTest {

    @Test
    fun `codes go back to the same error`() {
        listOf(
            AppError.MissingPassword,
            AppError.WrongPasswordUpdateInSettings,
            AppError.HtmlResponse,
            AppError.SheetRejected("aba protegida"),
            AppError.SheetRejected(null),
            AppError.ReimbursementRowNotFound,
            AppError.MonthClosed,
            AppError.PendingReimbursementsInMonth,
            AppError.PaymentMethodsInUse(listOf("Revolut", "Dinheiro")),
        ).forEach { error -> assertEquals(error, appErrorFromCode(error.toCode())) }
    }

    @Test
    fun `missing or unknown code is unexpected`() {
        assertEquals(AppError.Unexpected, appErrorFromCode(null))
        assertEquals(AppError.Unexpected, appErrorFromCode("Qualquer"))
    }
}
