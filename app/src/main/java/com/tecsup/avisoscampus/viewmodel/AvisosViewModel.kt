package com.tecsup.avisoscampus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.avisoscampus.model.Aviso
import com.tecsup.avisoscampus.model.OrigenAviso
import com.tecsup.avisoscampus.repository.AvisosRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class EstadoPermiso(val etiqueta: String) {
    SIN_PEDIR("Sin pedir"),
    CONCEDIDO("Permitido"),
    DENEGADO("Denegado")
}

class AvisosViewModel(
    private val repository: AvisosRepository = AvisosRepository()
) : ViewModel() {

    private val _estadoPermiso = MutableStateFlow(EstadoPermiso.SIN_PEDIR)
    val estadoPermiso: StateFlow<EstadoPermiso> = _estadoPermiso.asStateFlow()

    private val _eventos = MutableSharedFlow<Aviso>()
    val eventos: SharedFlow<Aviso> = _eventos.asSharedFlow()

    fun permisoRespondido(concedido: Boolean) {
        _estadoPermiso.value = if (concedido) EstadoPermiso.CONCEDIDO else EstadoPermiso.DENEGADO
    }

    fun avisarAhora() {
        viewModelScope.launch {
            val aviso = repository.registrarAviso(
                titulo = "Tarea lista",
                texto = "Tu entrega fue registrada",
                origen = OrigenAviso.BOTON
            )
            _eventos.emit(aviso)
        }
    }
}
