package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.category

import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CategoryRepository
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Áreas na ordem da planilha. Atualiza sozinho a cada mudança. */
class ObserveCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository,
) {
    operator fun invoke(): Flow<List<ExpenseCategory>> = repository.observeCategories()
}
