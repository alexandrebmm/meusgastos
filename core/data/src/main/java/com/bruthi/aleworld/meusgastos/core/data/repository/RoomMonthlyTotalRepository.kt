package com.bruthi.aleworld.meusgastos.core.data.repository

import android.util.Log
import com.bruthi.aleworld.meusgastos.core.data.di.IoDispatcher
import com.bruthi.aleworld.meusgastos.core.data.domain.model.CloseMonthResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SheetReadResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import com.bruthi.aleworld.meusgastos.core.data.mapper.monthlyTotals
import com.bruthi.aleworld.meusgastos.core.data.mapper.parseSheetMonthName
import com.bruthi.aleworld.meusgastos.core.data.sync.SheetsSyncWorker
import com.bruthi.aleworld.meusgastos.core.database.ExpenseDao
import com.bruthi.aleworld.meusgastos.core.database.PendingOperationDao
import com.bruthi.aleworld.meusgastos.core.database.PendingOperationEntity
import com.bruthi.aleworld.meusgastos.core.database.SheetMonthDao
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.model.AppErrorException
import com.bruthi.aleworld.meusgastos.core.model.MonthlyTotal
import com.bruthi.aleworld.meusgastos.core.model.REIMBURSEMENT_PLACE_PREFIX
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class RoomMonthlyTotalRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val sheetMonthDao: SheetMonthDao,
    private val pendingOperationDao: PendingOperationDao,
    private val expenseRepository: ExpenseRepository,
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
            return@withContext SheetReadResult.Failure(e.toAppsScriptError())
        }
        if (!response.ok) return@withContext response.code.toFailure(response.error)

        val months = response.months.orEmpty().mapNotNull(::parseSheetMonthName).distinct()
        // Os encerrados na planilha e os finalizados no celular que ainda vão para lá.
        val closed = response.closed?.let { names ->
            (names.mapNotNull(::parseSheetMonthName).map { it.toString() } +
                pendingOperationDao.getPendingClosedMonths()).distinct()
        }
        sheetMonthDao.replaceMonths(months.map { it.toString() }, closed)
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
                return@withContext SheetReadResult.Failure(e.toAppsScriptError())
            }
            if (!response.ok) return@withContext response.code.toFailure(response.error)

            sheetMonthDao.setTotal(month.toString(), response.total)
            SheetReadResult.Success
        }

    override fun observeClosedMonths(): Flow<Set<YearMonth>> =
        sheetMonthDao.observeClosedMonths().map { months -> months.map(YearMonth::parse).toSet() }

    override suspend fun closeMonth(month: YearMonth, currentMonth: YearMonth): CloseMonthResult =
        withContext(ioDispatcher) {
            if (month >= currentMonth) return@withContext CloseMonthResult.Failure(AppError.MonthNotPast)
            if (sheetMonthDao.isClosed(month.toString())) return@withContext CloseMonthResult.Success

            val fromDate = month.atDay(1)
            val toDate = month.atEndOfMonth()
            val sheetName = month.format(SheetsSyncWorker.SHEET_NAME_FORMATTER)
            // Sincronizado: está no celular e nada dele espera envio (gastos, edições,
            // ressarcimentos marcados no celular).
            val notSynced = expenseDao.countBetween(fromDate, toDate) == 0 ||
                expenseDao.countPendingBetween(fromDate, toDate) > 0 ||
                pendingOperationDao.countForSheetMonth(sheetName) > 0
            if (notSynced) return@withContext CloseMonthResult.Failure(AppError.MonthNotSynced)

            val unsettled = expenseDao.countUnsettledReimbursementsBetween(
                fromDate,
                toDate,
                placePattern = "$REIMBURSEMENT_PLACE_PREFIX%",
            )
            if (unsettled > 0) {
                return@withContext CloseMonthResult.Failure(AppError.PendingReimbursementsInMonth)
            }

            sheetMonthDao.setClosed(month.toString(), closed = true)
            pendingOperationDao.insert(
                PendingOperationEntity(
                    type = PendingOperationEntity.TYPE_CLOSE_MONTH,
                    sheetMonth = sheetName,
                    name = month.toString(),
                ),
            )
            expenseRepository.requestSync(month)
            CloseMonthResult.Success
        }

    /** A senha salva, ou o motivo de não dar para falar com a planilha. */
    private suspend fun tokenOrFailure(): Result<String> {
        if (!appsScriptConfig.isConfigured) {
            return Result.failure(AppErrorException(AppError.MissingAppsScriptUrl))
        }
        val password = credentialsRepository.currentPassword()
        if (password.isEmpty()) {
            return Result.failure(AppErrorException(AppError.MissingPassword))
        }
        return Result.success(password)
    }

    private fun Throwable.toFailure(): SheetReadResult = SheetReadResult.Failure(toAppsScriptError())

    private fun String?.toFailure(error: String?): SheetReadResult = SheetReadResult.Failure(
        when (this) {
            ERROR_CODE_UNAUTHORIZED -> AppError.WrongPassword
            ERROR_CODE_NOT_FOUND -> AppError.MonthSheetNotFound
            else -> AppError.SheetRejected(error)
        },
    )

    private companion object {
        const val TAG = "MonthlyTotalRepository"
    }
}
