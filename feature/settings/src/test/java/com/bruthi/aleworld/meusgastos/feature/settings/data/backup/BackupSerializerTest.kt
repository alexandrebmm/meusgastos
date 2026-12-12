package com.bruthi.aleworld.meusgastos.feature.settings.data.backup

import com.bruthi.aleworld.meusgastos.core.database.BudgetEntity
import com.bruthi.aleworld.meusgastos.core.database.ExpenseEntity
import com.bruthi.aleworld.meusgastos.core.database.RecurringExpenseEntity
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupContents
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSerializerTest {

    private val createdAt = LocalDateTime.of(2026, 12, 12, 1, 3, 5, 123_000_000)

    private val expense = ExpenseEntity(
        id = 10L,
        date = LocalDate.of(2026, 12, 5),
        amount = "6.50",
        paymentMethod = "ActivoBank",
        category = "Alimentação",
        place = "Pingo Doce",
        description = "Compras",
        synced = true,
        createdAt = createdAt,
        remoteId = "42",
    )
    private val reimbursement = ExpenseEntity(
        id = 11L,
        date = LocalDate.of(2026, 12, 5),
        amount = null,
        paymentMethod = null,
        category = "Alimentação",
        place = "ressarcimento Thiago",
        description = "Pingo Doce",
        createdAt = createdAt,
        reimbursementOfId = 10L,
        editPending = false,
        expectedReimbursement = "-3.25",
    )
    private val recurring = RecurringExpenseEntity(
        id = 1L,
        dayOfMonth = 1,
        amount = "650.00",
        paymentMethod = "ActivoBank",
        category = "Moradia",
        place = "Senhorio",
        description = "Renda",
        mode = "AUTO",
        lastHandledMonth = "2026-12",
    )
    private val budget = BudgetEntity(category = "Alimentação", monthlyLimit = "400")

    private val contents = BackupContents(createdAt, listOf(expense, reimbursement), listOf(recurring), listOf(budget))

    @Test
    fun `encode and decode keep everything`() {
        val decoded = BackupSerializer.decode(BackupSerializer.encode(contents))

        assertEquals(contents, decoded)
    }

    @Test
    fun `file says what it is`() {
        val json = BackupSerializer.encode(contents)

        assertTrue(json.contains("\"format\": \"meusgastos-backup\""))
        assertTrue(json.contains("\"version\": 1"))
    }

    @Test
    fun `other files and newer versions are refused`() {
        assertThrows(InvalidBackupException::class.java) { BackupSerializer.decode("{\"a\": 1}") }
        assertThrows(InvalidBackupException::class.java) { BackupSerializer.decode("não é json") }
        assertThrows(InvalidBackupException::class.java) {
            BackupSerializer.decode("{\"format\": \"meusgastos-backup\", \"version\": 99}")
        }
    }

    @Test
    fun `damaged expense is refused`() {
        val json = BackupSerializer.encode(contents).replace("\"2026-12-05\"", "\"ontem\"")

        assertThrows(InvalidBackupException::class.java) { BackupSerializer.decode(json) }
    }

    @Test
    fun `reimbursement link to a missing expense is dropped`() {
        val onlyReimbursement = contents.copy(expenses = listOf(reimbursement))

        val decoded = BackupSerializer.decode(BackupSerializer.encode(onlyReimbursement))

        assertNull(decoded.expenses.single().reimbursementOfId)
    }
}
