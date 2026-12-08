package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import kotlinx.coroutines.flow.Flow

/**
 * Áreas dos gastos. A lista manda na planilha (coluna C da aba Configurações): adicionar
 * e remover gravam primeiro lá (precisa de internet) e só depois no celular; a
 * sincronização também traz a lista da planilha, inclusive o que foi editado à mão.
 */
interface CategoryRepository {

    /** Áreas na ordem da planilha. Atualiza sozinho a cada mudança. */
    fun observeCategories(): Flow<List<ExpenseCategory>>

    /** Acrescenta uma Área no fim da lista, com as cores dadas (ARGB). */
    suspend fun addCategory(
        name: String,
        backgroundColor: Long,
        contentColor: Long,
    ): CategoryChangeResult

    /** Remove a Área [name]. Recusada se algum gasto (no celular ou na planilha) a usar. */
    suspend fun removeCategory(name: String): CategoryChangeResult
}

/** Resultado de adicionar ou remover uma Área. */
sealed interface CategoryChangeResult {
    data object Success : CategoryChangeResult

    /** Áreas que não podem ser removidas porque ainda há gastos com elas. */
    data class InUse(val names: List<String>) : CategoryChangeResult

    /** Nome inválido, repetido, sem internet, senha recusada etc. Nada foi alterado. */
    data class Failure(val message: String) : CategoryChangeResult
}
