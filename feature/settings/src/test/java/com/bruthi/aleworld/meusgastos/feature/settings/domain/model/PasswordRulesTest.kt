package com.bruthi.aleworld.meusgastos.feature.settings.domain.model

import com.bruthi.aleworld.meusgastos.feature.settings.presentation.CredentialsSetupDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.PasswordDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.SignInDialogState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordRulesTest {

    @Test
    fun `password meeting all requirements has nothing missing`() {
        assertEquals(emptyList<PasswordRequirement>(), missingPasswordRequirements("Nova@Senha1"))
    }

    @Test
    fun `empty password misses all requirements`() {
        assertEquals(PasswordRequirement.entries, missingPasswordRequirements(""))
    }

    @Test
    fun `each requirement is checked independently`() {
        assertEquals(listOf(PasswordRequirement.MIN_LENGTH), missingPasswordRequirements("Ab1@xyz"))
        assertEquals(listOf(PasswordRequirement.UPPERCASE), missingPasswordRequirements("abc1@xyz"))
        assertEquals(listOf(PasswordRequirement.LOWERCASE), missingPasswordRequirements("ABC1@XYZ"))
        assertEquals(listOf(PasswordRequirement.DIGIT), missingPasswordRequirements("Abcd@xyz"))
        assertEquals(listOf(PasswordRequirement.SPECIAL_CHARACTER), missingPasswordRequirements("Abcd1xyz"))
    }

    @Test
    fun `space does not count as special character`() {
        assertTrue(PasswordRequirement.SPECIAL_CHARACTER in missingPasswordRequirements("Abcd 1xyz"))
    }

    @Test
    fun `change is enabled only with identical confirmation`() {
        val base = PasswordDialogState(currentPassword = "atual", newPassword = "Nova@Senha1")
        assertFalse(base.copy(confirmPassword = "Nova@Senha").canConfirm)
        assertTrue(base.copy(confirmPassword = "Nova@Senha1").canConfirm)
    }

    @Test
    fun `change is disabled with wrong current password`() {
        val state = PasswordDialogState(
            currentPassword = "errada",
            newPassword = "Nova@Senha1",
            confirmPassword = "Nova@Senha1",
            isCurrentPasswordWrong = true,
        )
        assertFalse(state.canConfirm)
    }

    @Test
    fun `sign in requires login and password but not the security rules`() {
        val ok = SignInDialogState(login = "alexandre", password = "fraca")
        assertTrue(ok.canConfirm)
        assertFalse(ok.copy(login = "  ").canConfirm)
        assertFalse(ok.copy(password = "").canConfirm)
        assertFalse(ok.copy(isWrongCredentials = true).canConfirm)
        assertFalse(ok.copy(isSigningIn = true).canConfirm)
    }

    @Test
    fun `initial setup requires login strong password and confirmation`() {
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
