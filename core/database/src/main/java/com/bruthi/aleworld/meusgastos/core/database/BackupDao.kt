package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

/**
 * Leitura e troca, de uma vez, dos dados que só existem no celular, para o backup:
 * gastos (com ligações de ressarcimento, pendências e valores combinados), gastos
 * recorrentes e orçamentos.
 */
@Dao
abstract class BackupDao {

    @Query("SELECT * FROM expenses ORDER BY id")
    abstract suspend fun getAllExpenses(): List<ExpenseEntity>

    @Query("SELECT * FROM recurring_expenses ORDER BY id")
    abstract suspend fun getAllRecurringExpenses(): List<RecurringExpenseEntity>

    @Query("SELECT * FROM budgets")
    abstract suspend fun getAllBudgets(): List<BudgetEntity>

    @Query("SELECT COUNT(*) FROM expenses WHERE synced = 0 OR editPending = 1")
    abstract suspend fun countUnsent(): Int

    /**
     * Apaga gastos, recorrentes e orçamentos e grava os do backup, mantendo os ids (as
     * ligações de ressarcimento continuam valendo). Tudo ou nada.
     */
    @Transaction
    open suspend fun replaceAll(
        expenses: List<ExpenseEntity>,
        recurringExpenses: List<RecurringExpenseEntity>,
        budgets: List<BudgetEntity>,
    ) {
        deleteAllExpenses()
        deleteAllRecurringExpenses()
        deleteAllBudgets()
        // Primeiro os gastos sem ligação, depois os ressarcimentos (a chave estrangeira
        // aponta para um gasto que já precisa existir).
        val (linked, plain) = expenses.partition { it.reimbursementOfId != null }
        insertExpenses(plain)
        insertExpenses(linked)
        insertRecurringExpenses(recurringExpenses)
        insertBudgets(budgets)
    }

    @Query("DELETE FROM expenses")
    protected abstract suspend fun deleteAllExpenses()

    @Query("DELETE FROM recurring_expenses")
    protected abstract suspend fun deleteAllRecurringExpenses()

    @Query("DELETE FROM budgets")
    protected abstract suspend fun deleteAllBudgets()

    @Insert
    protected abstract suspend fun insertExpenses(entities: List<ExpenseEntity>)

    @Insert
    protected abstract suspend fun insertRecurringExpenses(entities: List<RecurringExpenseEntity>)

    @Insert
    protected abstract suspend fun insertBudgets(entities: List<BudgetEntity>)
}
