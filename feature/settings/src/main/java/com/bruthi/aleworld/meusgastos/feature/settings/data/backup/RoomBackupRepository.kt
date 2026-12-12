package com.bruthi.aleworld.meusgastos.feature.settings.data.backup

import android.content.Context
import android.net.Uri
import android.util.Log
import com.bruthi.aleworld.meusgastos.core.data.di.IoDispatcher
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.service.RecurringExpensesTrigger
import com.bruthi.aleworld.meusgastos.core.database.BackupDao
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupContents
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupExportResult
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupReadResult
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupSummary
import com.bruthi.aleworld.meusgastos.feature.settings.domain.repository.BackupRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Singleton
class RoomBackupRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: BackupDao,
    private val expenseRepository: ExpenseRepository,
    private val recurringExpensesTrigger: RecurringExpensesTrigger,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BackupRepository {

    override suspend fun export(uri: Uri): BackupExportResult = withContext(ioDispatcher) {
        val contents = BackupContents(
            createdAt = LocalDateTime.now(),
            expenses = dao.getAllExpenses(),
            recurringExpenses = dao.getAllRecurringExpenses(),
            budgets = dao.getAllBudgets(),
        )
        try {
            val stream = context.contentResolver.openOutputStream(uri, "wt")
                ?: return@withContext BackupExportResult.Failure("Não foi possível criar o arquivo.")
            stream.bufferedWriter(Charsets.UTF_8).use { it.write(BackupSerializer.encode(contents)) }
            BackupExportResult.Success(contents.summary())
        } catch (e: IOException) {
            Log.e(TAG, "Falha ao gravar o backup", e)
            BackupExportResult.Failure("Não foi possível gravar o arquivo de backup.")
        } catch (e: SecurityException) {
            Log.e(TAG, "Sem permissão para gravar o backup", e)
            BackupExportResult.Failure("Não foi possível gravar o arquivo de backup.")
        }
    }

    override suspend fun read(uri: Uri): BackupReadResult = withContext(ioDispatcher) {
        try {
            val json = context.contentResolver.openInputStream(uri)
                ?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
                ?: return@withContext BackupReadResult.Failure("Não foi possível abrir o arquivo.")
            val contents = BackupSerializer.decode(json)
            BackupReadResult.Success(contents, contents.summary(unsentOnDevice = dao.countUnsent()))
        } catch (e: InvalidBackupException) {
            BackupReadResult.Failure(e.message.orEmpty())
        } catch (e: IOException) {
            Log.e(TAG, "Falha ao ler o backup", e)
            BackupReadResult.Failure("Não foi possível ler o arquivo de backup.")
        } catch (e: SecurityException) {
            Log.e(TAG, "Sem permissão para ler o backup", e)
            BackupReadResult.Failure("Não foi possível ler o arquivo de backup.")
        }
    }

    override suspend fun restore(contents: BackupContents) {
        withContext(ioDispatcher) {
            dao.replaceAll(contents.expenses, contents.recurringExpenses, contents.budgets)
        }
        // Envia o que não estava na planilha e atualiza o mês atual; confere os recorrentes.
        expenseRepository.requestSync()
        recurringExpensesTrigger.runNow()
    }

    private companion object {
        const val TAG = "BackupRepository"
    }
}

/** Resumo do que há em [this]. */
fun BackupContents.summary(unsentOnDevice: Int = 0) = BackupSummary(
    createdAt = createdAt,
    expenseCount = expenses.size,
    recurringCount = recurringExpenses.size,
    budgetCount = budgets.size,
    unsentOnDevice = unsentOnDevice,
)
