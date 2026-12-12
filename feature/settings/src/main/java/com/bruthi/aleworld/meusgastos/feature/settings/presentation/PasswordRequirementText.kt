package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.MIN_PASSWORD_LENGTH
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.PasswordRequirement

/** "Precisa ter uma letra maiúscula, um número" (os critérios que faltam). */
@Composable
internal fun List<PasswordRequirement>.missingRequirementsText(): String {
    val context = LocalContext.current
    val requirements = joinToString { requirement ->
        when (requirement) {
            PasswordRequirement.MIN_LENGTH ->
                context.getString(R.string.password_requirement_min_length, MIN_PASSWORD_LENGTH)
            PasswordRequirement.UPPERCASE -> context.getString(R.string.password_requirement_uppercase)
            PasswordRequirement.LOWERCASE -> context.getString(R.string.password_requirement_lowercase)
            PasswordRequirement.DIGIT -> context.getString(R.string.password_requirement_digit)
            PasswordRequirement.SPECIAL_CHARACTER ->
                context.getString(R.string.password_requirement_special_character)
        }
    }
    return stringResource(R.string.password_needs, requirements)
}
