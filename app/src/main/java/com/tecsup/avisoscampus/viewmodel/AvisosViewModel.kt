package com.tecsup.avisoscampus.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class EstadoPermiso(val etiqueta: String) {
    SIN_PEDIR("Sin pedir"),
    CONCEDIDO("Permitido"),
    DENEGADO("Denegado")
}

class AvisosViewModel : ViewModel() {

    private val _estadoPermiso = MutableStateFlow(EstadoPermiso.SIN_PEDIR)
    val estadoPermiso: StateFlow<EstadoPermiso> = _estadoPermiso.asStateFlow()

    fun permisoRespondido(concedido: Boolean) {
        _estadoPermiso.value = if (concedido) EstadoPermiso.CONCEDIDO else EstadoPermiso.DENEGADO
    }
}
