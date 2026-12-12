package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Situação da sincronização com a planilha, para avisar o usuário. */
data class SyncStatus(
    /** Gastos novos ou editados e operações da fila que ainda não foram enviados à planilha. */
    val pendingCount: Int = 0,
    val state: SyncState = SyncState.IDLE,
    /** Motivo da última falha, com [state] = [SyncState.FAILED]. */
    val error: AppError? = null,
    /** Operações (ressarcimentos, Formas) que a planilha recusou e esperam "Tentar agora" ou "Descartar". */
    val failedOperationCount: Int = 0,
    /** Motivo da recusa mais recente, com [failedOperationCount] > 0. */
    val failedOperationError: AppError? = null,
) {
    /** Há algo a avisar: gastos esperando envio, uma falha ou operações recusadas. */
    val needsAttention: Boolean
        get() = pendingCount > 0 || state == SyncState.FAILED || failedOperationCount > 0
}

enum class SyncState {
    /** Nada agendado nem rodando. */
    IDLE,

    /** Agendada, esperando a internet (ou a próxima tentativa depois de um erro). */
    WAITING,

    /** Rodando agora. */
    RUNNING,

    /** A última sincronização falhou e não vai tentar de novo sozinha. */
    FAILED,
}
