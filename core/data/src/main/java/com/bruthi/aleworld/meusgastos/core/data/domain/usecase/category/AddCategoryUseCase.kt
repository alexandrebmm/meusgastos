package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.category

import com.bruthi.aleworld.meusgastos.core.data.domain.model.ConfigListChangeResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CategoryRepository
import javax.inject.Inject

/** Acrescenta uma Área no fim da lista (primeiro na planilha, depois no celular). */
class AddCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository,
) {
    suspend operator fun invoke(
        name: String,
        backgroundColor: Long,
        contentColor: Long,
    ): ConfigListChangeResult =
        repository.addCategory(name, backgroundColor, contentColor)
}
