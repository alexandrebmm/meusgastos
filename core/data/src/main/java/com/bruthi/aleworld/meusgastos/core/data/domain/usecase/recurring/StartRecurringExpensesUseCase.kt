package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.recurring

import com.bruthi.aleworld.meusgastos.core.data.domain.service.RecurringExpensesTrigger
import javax.inject.Inject

/** Ao abrir o app: agenda a conferência diária dos gastos recorrentes e confere agora. */
class StartRecurringExpensesUseCase @Inject constructor(
    private val trigger: RecurringExpensesTrigger,
) {
    operator fun invoke() {
        trigger.scheduleDaily()
        trigger.runNow()
    }
}
