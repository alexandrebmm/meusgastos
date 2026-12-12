package com.bruthi.aleworld.meusgastos.core.data.domain.model

/** Situação da sincronização com a planilha, para avisar o usuário. */
data class SyncStatus(
    /** Gastos novos ou editados que ainda não foram enviados à planilha. */
    val pendingCount: Int = 0,
    val state: SyncState = SyncState.IDLE,
    /** Motivo da última falha (já pronto para exibir), com [state] = [SyncState.FAILED]. */
    val errorMessage: String? = null,
) {
    /** Há algo a avisar: gastos esperando envio ou uma falha. */
    val needsAttention: Boolean get() = pendingCount > 0 || state == SyncState.FAILED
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
