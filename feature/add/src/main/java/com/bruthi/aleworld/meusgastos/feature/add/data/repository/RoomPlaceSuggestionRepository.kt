package com.bruthi.aleworld.meusgastos.feature.add.data.repository

import com.bruthi.aleworld.meusgastos.core.data.di.IoDispatcher
import com.bruthi.aleworld.meusgastos.core.data.mapper.byLowercaseName
import com.bruthi.aleworld.meusgastos.core.data.mapper.paymentMethodsByLowercaseName
import com.bruthi.aleworld.meusgastos.core.data.mapper.toDomain
import com.bruthi.aleworld.meusgastos.core.database.CategoryDao
import com.bruthi.aleworld.meusgastos.core.database.ExpenseDao
import com.bruthi.aleworld.meusgastos.core.database.PaymentMethodDao
import com.bruthi.aleworld.meusgastos.feature.add.data.mapper.buildPlaceSuggestions
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.PlaceSuggestionRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

/** Sugestões montadas a partir dos gastos do Room (ver [buildPlaceSuggestions]). */
@Singleton
class RoomPlaceSuggestionRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
    private val paymentMethodDao: PaymentMethodDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PlaceSuggestionRepository {

    override fun observePlaceSuggestions(): Flow<List<PlaceSuggestion>> =
        combine(
            expenseDao.observePlaceUsages(),
            categoryDao.observeAll(),
            paymentMethodDao.observeAll(),
        ) { usages, categories, paymentMethods ->
            buildPlaceSuggestions(
                usages = usages,
                categories = categories.map { it.toDomain() }.byLowercaseName(),
                paymentMethods = paymentMethods.map { it.toDomain() }.paymentMethodsByLowercaseName(),
            )
        }.flowOn(ioDispatcher)
}
