package com.bruthi.aleworld.meusgastos.core.data.domain.repository

import com.bruthi.aleworld.meusgastos.core.data.domain.model.CloseMonthResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SheetReadResult
import com.bruthi.aleworld.meusgastos.core.model.MonthlyTotal
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

/** Totais mês a mês da tela "Detalhes". */
interface MonthlyTotalRepository {
    /**
     * Um item por mês, do mais recente para o mais antigo: os meses com gastos no celular
     * (total somado no celular) e as abas de mês da planilha que não estão no celular
     * (total da célula B1, se já foi trazido). Atualiza sozinho a cada mudança.
     */
    fun observeMonthlyTotals(): Flow<List<MonthlyTotal>>

    /** Atualiza a lista de abas de mês da planilha (precisa de internet). */
    suspend fun refreshSheetMonths(): SheetReadResult

    /** Traz só o total (célula B1) da aba de [month] (precisa de internet). */
    suspend fun syncSheetTotal(month: YearMonth): SheetReadResult

    /** Meses encerrados (finalizados). Atualiza sozinho a cada mudança. */
    fun observeClosedMonths(): Flow<Set<YearMonth>>

    /**
     * Finaliza [month] (offline-first): o mês fica encerrado no celular na hora e a linha
     * "encerrado" vai para a planilha pela fila de envio (`SheetsSyncWorker`). Só vale para
     * um mês anterior a [currentMonth], que esteja no celular, sem nada esperando envio e
     * sem ressarcimentos pendentes. Um mês já encerrado devolve sucesso sem mudar nada.
     */
    suspend fun closeMonth(month: YearMonth, currentMonth: YearMonth = YearMonth.now()): CloseMonthResult
}
