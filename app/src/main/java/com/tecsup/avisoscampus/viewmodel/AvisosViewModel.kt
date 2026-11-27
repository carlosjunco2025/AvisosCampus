package com.tecsup.avisoscampus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.avisoscampus.model.Aviso
import com.tecsup.avisoscampus.model.OrigenAviso
import com.tecsup.avisoscampus.repository.AvisosRepository
import com.tecsup.avisoscampus.repository.AvisosRepositoryImpl
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
    private val repository: AvisosRepository = AvisosRepositoryImpl()
) : ViewModel() {

    val avisos: StateFlow<List<Aviso>> = repository.avisos

    private val _estadoPermiso = MutableStateFlow(EstadoPermiso.SIN_PEDIR)
    val estadoPermiso: StateFlow<EstadoPermiso> = _estadoPermiso.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _eventos = MutableSharedFlow<Aviso>()
    val eventos: SharedFlow<Aviso> = _eventos.asSharedFlow()

    private val _faltan = MutableStateFlow<Int?>(null)
    val faltan: StateFlow<Int?> = _faltan.asStateFlow()

    private val _escuchandoAvion = MutableStateFlow(false)
    val escuchandoAvion: StateFlow<Boolean> = _escuchandoAvion.asStateFlow()

    private var recordatorioJob: Job? = null

    fun permisoRespondido(concedido: Boolean) {
        if (concedido) {
            _mensaje.value = null
            _estadoPermiso.value = EstadoPermiso.CONCEDIDO
        } else {
            _estadoPermiso.value = EstadoPermiso.DENEGADO
        }
    }

    fun noSePudoMostrar() {
        _mensaje.value = "Sin permiso: el aviso se guardó en el historial, pero no se mostró"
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

    fun recordarEn(segundos: Int = 10) {
        if (recordatorioJob?.isActive == true) return
        recordatorioJob = viewModelScope.launch {
            try {
                for (i in segundos downTo 1) {
                    _faltan.value = i
                    delay(1000)
                }
                val aviso = repository.registrarAviso(
                    titulo = "Recordatorio",
                    texto = "Revisa tu laboratorio pendiente",
                    origen = OrigenAviso.RECORDATORIO
                )
                _eventos.emit(aviso)
            } finally {
                _faltan.value = null
            }
        }
    }

    fun cancelarRecordatorio() {
        recordatorioJob?.cancel()
        recordatorioJob = null
    }

    fun cambiarEscucha(valor: Boolean) {
        _escuchandoAvion.value = valor
    }

    fun alCambiarModoAvion(activo: Boolean) {
        viewModelScope.launch {
            val texto = if (activo) "Activado" else "Desactivado"
            val aviso = repository.registrarAviso(
                titulo = "Modo avión",
                texto = texto,
                origen = OrigenAviso.MODO_AVION
            )
            _eventos.emit(aviso)
        }
    }

    fun eliminarAviso(id: Int) {
        repository.eliminarAviso(id)
    }

    fun limpiarHistorial() {
        repository.limpiarHistorial()
    }
}
