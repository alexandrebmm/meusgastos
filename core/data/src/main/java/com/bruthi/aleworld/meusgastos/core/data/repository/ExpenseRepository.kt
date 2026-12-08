package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import java.math.BigDecimal
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    /**
     * Persiste a despesa localmente (fonte única de verdade) e agenda a
     * sincronização com o Google Sheets em segundo plano. Retorna assim que
     * a gravação local termina — nunca espera pela rede.
     */
    suspend fun addExpense(expense: Expense)

    /**
     * Marca uma linha de ressarcimento como ressarcida, preenchendo [amount] e
     * [paymentMethod] e trocando a data para hoje. A linha continua no mesmo lugar (logo
     * abaixo do gasto original, na aba do mês dele), mesmo que hoje seja de outro mês. Se a linha já foi enviada, atualiza primeiro a planilha e só depois
     * o celular (precisa de internet); se ainda está pendente, só o celular (ela vai para
     * a planilha já preenchida na próxima sincronização).
     */
    suspend fun settleReimbursement(
        expenseId: Long,
        amount: BigDecimal,
        paymentMethod: PaymentMethod,
    ): SettleReimbursementResult

    /** Gastos de [month] guardados no celular, por data. Atualiza sozinho a cada mudança. */
    fun observeExpenses(month: YearMonth): Flow<List<Expense>>

    /**
     * true enquanto a sincronização com a planilha estiver rodando de fato (não conta
     * quando está só agendada, esperando internet).
     */
    val isSyncing: Flow<Boolean>

    /** Meses com pelo menos um gasto no celular, do mais recente para o mais antigo. */
    fun observeMonthsWithExpenses(): Flow<List<YearMonth>>

    /**
     * Agenda uma sincronização em segundo plano: envia os gastos pendentes e depois traz
     * da planilha os gastos da aba de [month] (por padrão, o mês atual). Só roda quando
     * houver internet.
     */
    fun requestSync(month: YearMonth = YearMonth.now())
}
