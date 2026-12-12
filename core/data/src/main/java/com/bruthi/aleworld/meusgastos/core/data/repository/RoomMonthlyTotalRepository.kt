package com.bruthi.aleworld.meusgastos.core.data.repository

import android.util.Log
import com.bruthi.aleworld.meusgastos.core.data.di.IoDispatcher
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SheetReadResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import com.bruthi.aleworld.meusgastos.core.data.mapper.monthlyTotals
import com.bruthi.aleworld.meusgastos.core.data.mapper.parseSheetMonthName
import com.bruthi.aleworld.meusgastos.core.data.sync.SheetsSyncWorker
import com.bruthi.aleworld.meusgastos.core.database.ExpenseDao
import com.bruthi.aleworld.meusgastos.core.database.SheetMonthDao
import com.bruthi.aleworld.meusgastos.core.database.SheetMonthEntity
import com.bruthi.aleworld.meusgastos.core.model.MonthlyTotal
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptApiService
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptConfig
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_NOT_FOUND
import com.bruthi.aleworld.meusgastos.core.network.dto.ERROR_CODE_UNAUTHORIZED
import com.bruthi.aleworld.meusgastos.core.network.dto.GetMonthSheetsRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.GetMonthTotalRequest
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

@Singleton
class RoomMonthlyTotalRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val sheetMonthDao: SheetMonthDao,
    private val credentialsRepository: CredentialsRepository,
    private val appsScriptApiService: AppsScriptApiService,
    private val appsScriptConfig: AppsScriptConfig,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : MonthlyTotalRepository {

    override fun observeMonthlyTotals(): Flow<List<MonthlyTotal>> =
        combine(expenseDao.observeMonthlyAmounts(), sheetMonthDao.observeAll(), ::monthlyTotals)

    override suspend fun refreshSheetMonths(): SheetReadResult = withContext(ioDispatcher) {
        val token = tokenOrFailure().getOrElse { return@withContext it.toFailure() }
        val response = try {
            appsScriptApiService.getMonthSheets(GetMonthSheetsRequest(token = token))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao listar as abas dos meses", e)
            return@withContext SheetReadResult.Failure(e.toAppsScriptErrorMessage())
        }
        if (!response.ok) return@withContext response.code.toFailure(response.error)

        val months = response.months.orEmpty().mapNotNull(::parseSheetMonthName).distinct()
        sheetMonthDao.replaceMonths(months.map { it.toString() })
        SheetReadResult.Success
    }

    override suspend fun syncSheetTotal(month: YearMonth): SheetReadResult =
        withContext(ioDispatcher) {
            val token = tokenOrFailure().getOrElse { return@withContext it.toFailure() }
            val response = try {
                appsScriptApiService.getMonthTotal(
                    GetMonthTotalRequest(
                        token = token,
                        month = month.format(SheetsSyncWorker.SHEET_NAME_FORMATTER),
                    ),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Erro ao ler o total de $month", e)
                return@withContext SheetReadResult.Failure(e.toAppsScriptErrorMessage())
            }
            if (!response.ok) return@withContext response.code.toFailure(response.error)

            sheetMonthDao.upsert(SheetMonthEntity(month = month.toString(), total = response.total))
            SheetReadResult.Success
        }

    /** A senha salva, ou o motivo de não dar para falar com a planilha. */
    private suspend fun tokenOrFailure(): Result<String> {
        if (!appsScriptConfig.isConfigured) {
            return Result.failure(IllegalStateException("Informe a URL do Apps Script nas Configurações."))
        }
        val password = credentialsRepository.currentPassword()
        if (password.isEmpty()) {
            return Result.failure(IllegalStateException("Configure a senha da planilha nas Configurações."))
        }
        return Result.success(password)
    }

    private fun Throwable.toFailure(): SheetReadResult =
        SheetReadResult.Failure(message ?: UNEXPECTED_ERROR_MESSAGE)

    private fun String?.toFailure(error: String?): SheetReadResult = SheetReadResult.Failure(
        when (this) {
            ERROR_CODE_UNAUTHORIZED -> "A senha salva no app não confere com a da planilha."
            ERROR_CODE_NOT_FOUND -> "A aba desse mês não existe mais na planilha."
            else -> "A planilha recusou a operação: ${error ?: "erro desconhecido"}"
        },
    )

    private companion object {
        const val TAG = "MonthlyTotalRepository"
    }
}
