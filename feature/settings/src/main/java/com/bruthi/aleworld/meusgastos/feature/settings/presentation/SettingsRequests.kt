package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Pedidos feitos de fora da tela de Configurações (ex.: o guia do primeiro acesso pede para
 * abrir o popup "URL do Apps Script"). Fica guardado até a tela de Configurações atender.
 */
@Singleton
class SettingsRequests @Inject constructor() {

    private val _openAppsScriptUrlDialog = MutableStateFlow(false)
    val openAppsScriptUrlDialog: StateFlow<Boolean> = _openAppsScriptUrlDialog

    fun requestAppsScriptUrlDialog() {
        _openAppsScriptUrlDialog.value = true
    }

    fun consumeAppsScriptUrlDialog() {
        _openAppsScriptUrlDialog.value = false
    }
}
