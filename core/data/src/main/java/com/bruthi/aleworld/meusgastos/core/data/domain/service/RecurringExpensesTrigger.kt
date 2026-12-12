package com.bruthi.aleworld.meusgastos.core.data.domain.service

/**
 * Pede para conferir agora se há gasto recorrente vencendo hoje. Implementado pela
 * funcionalidade de gastos recorrentes (`:feature:add`); fica aqui para quem não depende
 * dela (ex.: a restauração do backup) poder pedir a conferência.
 */
interface RecurringExpensesTrigger {
    fun runNow()
}
