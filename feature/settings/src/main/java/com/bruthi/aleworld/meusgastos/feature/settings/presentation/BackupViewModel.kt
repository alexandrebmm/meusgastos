package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupExportResult
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupReadResult
import com.bruthi.aleworld.meusgastos.feature.settings.domain.usecase.ExportBackupUseCase
import com.bruthi.aleworld.meusgastos.feature.settings.domain.usecase.ReadBackupUseCase
import com.bruthi.aleworld.meusgastos.feature.settings.domain.usecase.RestoreBackupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * "Backup": exporta os dados do celular para um arquivo e importa de volta. Importar
 * primeiro lê o arquivo e pede a confirmação (com o resumo); só então troca os dados.
 */
@HiltViewModel
class BackupViewModel @Inject constructor(
    private val exportBackup: ExportBackupUseCase,
    private val readBackup: ReadBackupUseCase,
    private val restoreBackup: RestoreBackupUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    /** Arquivo criado pelo seletor do Android; null se o usuário desistiu. */
    fun onExportFileChosen(uri: Uri?) {
        if (uri == null) return
        _uiState.update { it.copy(isWorking = true) }
        viewModelScope.launch {
            val message = when (val result = exportBackup(uri)) {
                is BackupExportResult.Success -> uiText(R.string.backup_saved, result.summary.countsLabel())
                is BackupExportResult.Failure -> result.error.toUiText()
            }
            _uiState.update { it.copy(isWorking = false, message = message) }
        }
    }

    /** Arquivo escolhido para importar; null se o usuário desistiu. */
    fun onImportFileChosen(uri: Uri?) {
        if (uri == null) return
        _uiState.update { it.copy(isWorking = true) }
        viewModelScope.launch {
            when (val result = readBackup(uri)) {
                is BackupReadResult.Success -> _uiState.update {
                    it.copy(isWorking = false, pendingImport = PendingImport(result.contents, result.summary))
                }
                is BackupReadResult.Failure -> _uiState.update {
                    it.copy(isWorking = false, message = result.error.toUiText())
                }
            }
        }
    }

    fun onImportConfirmed() {
        val pending = _uiState.value.pendingImport ?: return
        _uiState.update { it.copy(isWorking = true, pendingImport = null) }
        viewModelScope.launch {
            restoreBackup(pending.contents)
            _uiState.update {
                it.copy(isWorking = false, message = uiText(R.string.backup_imported, pending.summary.countsLabel()))
            }
        }
    }

    fun onImportDismissed() {
        _uiState.update { it.copy(pendingImport = null) }
    }

    /** A snackbar já exibiu [BackupUiState.message]. */
    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }
}
