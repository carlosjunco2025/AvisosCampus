package com.tecsup.avisoscampus.repository

import com.tecsup.avisoscampus.model.Aviso
import com.tecsup.avisoscampus.model.OrigenAviso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicInteger

interface AvisosRepository {
    val avisos: StateFlow<List<Aviso>>
    fun registrarAviso(titulo: String, texto: String, origen: OrigenAviso): Aviso
    fun agregarAviso(titulo: String, texto: String, origen: OrigenAviso): Aviso
    fun eliminarAviso(id: Int)
    fun limpiarHistorial()
}

class AvisosRepositoryImpl : AvisosRepository {
    private val nextId = AtomicInteger(1)
    private val _avisos = MutableStateFlow<List<Aviso>>(emptyList())
    override val avisos: StateFlow<List<Aviso>> = _avisos.asStateFlow()

    override fun registrarAviso(titulo: String, texto: String, origen: OrigenAviso): Aviso {
        val aviso = Aviso(
            id = nextId.getAndIncrement(),
            titulo = titulo,
            texto = texto,
            origen = origen
        )
        _avisos.value = listOf(aviso) + _avisos.value
        return aviso
    }

    override fun agregarAviso(titulo: String, texto: String, origen: OrigenAviso): Aviso {
        return registrarAviso(titulo, texto, origen)
    }

    override fun eliminarAviso(id: Int) {
        _avisos.value = _avisos.value.filter { it.id != id }
    }

    override fun limpiarHistorial() {
        _avisos.value = emptyList()
    }
}
