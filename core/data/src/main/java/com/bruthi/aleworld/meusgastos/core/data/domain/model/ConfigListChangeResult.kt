package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Resultado de adicionar ou remover um item de uma lista das Configurações (Área ou Forma). */
sealed interface ConfigListChangeResult {
    data object Success : ConfigListChangeResult

    /** Itens que não podem ser removidos porque ainda há gastos com eles. */
    data class InUse(val names: List<String>) : ConfigListChangeResult

    /** Nome inválido, repetido, sem internet, senha recusada etc. Nada foi alterado. */
    data class Failure(val error: AppError) : ConfigListChangeResult
}
