package com.bruthi.aleworld.meusgastos.core.data.domain.service

/**
 * Agenda a conferência dos gastos recorrentes. Implementado pela funcionalidade de gastos
 * recorrentes (`:feature:add`); fica aqui para quem não depende dela (o `:app` ao abrir e a
 * restauração do backup) poder pedir a conferência.
 */
interface RecurringExpensesTrigger {
    /** Agenda a conferência diária; chamar de novo não cria outra. */
    fun scheduleDaily()

    /** Confere agora se há gasto recorrente vencendo hoje. */
    fun runNow()
}
