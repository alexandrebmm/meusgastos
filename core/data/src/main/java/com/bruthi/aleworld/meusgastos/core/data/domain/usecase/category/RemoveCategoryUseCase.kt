package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.category

import com.bruthi.aleworld.meusgastos.core.data.domain.model.ConfigListChangeResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CategoryRepository
import javax.inject.Inject

/** Remove uma Área; recusada se algum gasto ainda a usar. */
class RemoveCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository,
) {
    suspend operator fun invoke(name: String): ConfigListChangeResult =
        repository.removeCategory(name)
}
