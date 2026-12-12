package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupSummary
import com.bruthi.aleworld.meusgastos.feature.settings.resolveForTest
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupUiStateTest {

    private val createdAt = LocalDateTime.of(2026, 12, 12, 1, 3)

    @Test
    fun `counts use singular and plural`() {
        assertEquals(
            "234 gastos, 1 recorrente e 0 orçamentos",
            BackupSummary(createdAt, 234, 1, 0).countsLabel().resolveForTest(),
        )
    }

    @Test
    fun `confirmation warns about expenses not sent yet`() {
        val withUnsent = BackupSummary(createdAt, 10, 0, 0, unsentOnDevice = 2).importConfirmationText().resolveForTest()
        val withoutUnsent = BackupSummary(createdAt, 10, 0, 0).importConfirmationText().resolveForTest()

        assertTrue(withUnsent.startsWith("Backup de 12/12/2026 às 01:03: 10 gastos"))
        assertTrue(withUnsent.contains("2 gastos deste celular ainda não foram para a planilha e serão perdidos"))
        assertFalse(withoutUnsent.contains("Atenção"))
    }

    @Test
    fun `file name has the date`() {
        assertEquals("meusgastos-backup-2026-12-12.json", backupFileName(LocalDate.of(2026, 12, 12)))
    }
}
