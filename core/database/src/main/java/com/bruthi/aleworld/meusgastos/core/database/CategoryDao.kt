package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CategoryDao {

    /** Áreas na ordem da planilha. Atualiza sozinho a cada mudança. */
    @Query("SELECT * FROM categories ORDER BY position")
    abstract fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY position")
    abstract suspend fun getAll(): List<CategoryEntity>

    /** Quantos gastos do celular usam a Área [name] (sem diferenciar maiúsculas). */
    @Query("SELECT COUNT(*) FROM expenses WHERE category = :name COLLATE NOCASE")
    abstract suspend fun countExpensesWith(name: String): Int

    /** Troca a lista inteira pela da planilha. */
    @Transaction
    open suspend fun replaceAll(categories: List<CategoryEntity>) {
        deleteAll()
        insertAll(categories)
    }

    @Query("DELETE FROM categories")
    abstract suspend fun deleteAll()

    @Insert
    abstract suspend fun insertAll(categories: List<CategoryEntity>)
}
