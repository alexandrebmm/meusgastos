package com.bruthi.aleworld.meusgastos.feature.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.backup.BackupExportResult
import com.bruthi.aleworld.meusgastos.core.data.backup.BackupReadResult
import com.bruthi.aleworld.meusgastos.core.data.backup.BackupRepository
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
    private val repository: BackupRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    /** Arquivo criado pelo seletor do Android; null se o usuário desistiu. */
    fun onExportFileChosen(uri: Uri?) {
        if (uri == null) return
        _uiState.update { it.copy(isWorking = true) }
        viewModelScope.launch {
            val message = when (val result = repository.export(uri)) {
                is BackupExportResult.Success -> "Backup salvo: ${result.summary.countsLabel()}."
                is BackupExportResult.Failure -> result.message
            }
            _uiState.update { it.copy(isWorking = false, message = message) }
        }
    }

    /** Arquivo escolhido para importar; null se o usuário desistiu. */
    fun onImportFileChosen(uri: Uri?) {
        if (uri == null) return
        _uiState.update { it.copy(isWorking = true) }
        viewModelScope.launch {
            when (val result = repository.read(uri)) {
                is BackupReadResult.Success -> _uiState.update {
                    it.copy(isWorking = false, pendingImport = PendingImport(result.contents, result.summary))
                }
                is BackupReadResult.Failure -> _uiState.update {
                    it.copy(isWorking = false, message = result.message)
                }
            }
        }
    }

    fun onImportConfirmed() {
        val pending = _uiState.value.pendingImport ?: return
        _uiState.update { it.copy(isWorking = true, pendingImport = null) }
        viewModelScope.launch {
            repository.restore(pending.contents)
            _uiState.update {
                it.copy(isWorking = false, message = "Backup importado: ${pending.summary.countsLabel()}.")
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
