package com.bruthi.aleworld.meusgastos.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordRulesTest {

    @Test
    fun `senha que cumpre todos os criterios nao tem pendencias`() {
        assertEquals(emptyList<PasswordRequirement>(), missingPasswordRequirements("Nova@Senha1"))
    }

    @Test
    fun `senha vazia tem todas as pendencias`() {
        assertEquals(PasswordRequirement.entries, missingPasswordRequirements(""))
    }

    @Test
    fun `cada criterio e verificado isoladamente`() {
        assertEquals(listOf(PasswordRequirement.MIN_LENGTH), missingPasswordRequirements("Ab1@xyz"))
        assertEquals(listOf(PasswordRequirement.UPPERCASE), missingPasswordRequirements("abc1@xyz"))
        assertEquals(listOf(PasswordRequirement.LOWERCASE), missingPasswordRequirements("ABC1@XYZ"))
        assertEquals(listOf(PasswordRequirement.DIGIT), missingPasswordRequirements("Abcd@xyz"))
        assertEquals(listOf(PasswordRequirement.SPECIAL_CHARACTER), missingPasswordRequirements("Abcd1xyz"))
    }

    @Test
    fun `espaco nao conta como caractere especial`() {
        assertTrue(PasswordRequirement.SPECIAL_CHARACTER in missingPasswordRequirements("Abcd 1xyz"))
    }

    @Test
    fun `alterar so fica ativo com confirmacao identica`() {
        val base = PasswordDialogState(currentPassword = "atual", newPassword = "Nova@Senha1")
        assertFalse(base.copy(confirmPassword = "Nova@Senha").canConfirm)
        assertTrue(base.copy(confirmPassword = "Nova@Senha1").canConfirm)
    }

    @Test
    fun `alterar fica inativo com senha atual incorreta`() {
        val state = PasswordDialogState(
            currentPassword = "errada",
            newPassword = "Nova@Senha1",
            confirmPassword = "Nova@Senha1",
            isCurrentPasswordWrong = true,
        )
        assertFalse(state.canConfirm)
    }

    @Test
    fun `sem senha atual nao exige criterios so confirmacao identica`() {
        val base = PasswordDialogState(requiresCurrentPassword = false, newPassword = "fraca")
        assertTrue(base.copy(confirmPassword = "fraca").canConfirm)
        assertFalse(base.copy(confirmPassword = "fraco").canConfirm)
    }

    @Test
    fun `configuracao inicial exige login senha forte e confirmacao`() {
        val ok = CredentialsSetupDialogState(
            login = "alexandre",
            password = "Nova@Senha1",
            confirmPassword = "Nova@Senha1",
        )
        assertTrue(ok.canConfirm)
        assertFalse(ok.copy(login = "  ").canConfirm)
        assertFalse(ok.copy(password = "fraca", confirmPassword = "fraca").canConfirm)
        assertFalse(ok.copy(confirmPassword = "Nova@Senha2").canConfirm)
        assertFalse(ok.copy(isSaving = true).canConfirm)
    }
}
