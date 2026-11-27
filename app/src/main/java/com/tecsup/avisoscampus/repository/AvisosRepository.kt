package com.tecsup.avisoscampus.repository

import com.tecsup.avisoscampus.model.Aviso
import com.tecsup.avisoscampus.model.OrigenAviso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicInteger

class AvisosRepository {
    private val nextId = AtomicInteger(1)
    private val _avisos = MutableStateFlow<List<Aviso>>(emptyList())
    val avisos: StateFlow<List<Aviso>> = _avisos.asStateFlow()

    fun registrarAviso(titulo: String, texto: String, origen: OrigenAviso): Aviso {
        val aviso = Aviso(
            id = nextId.getAndIncrement(),
            titulo = titulo,
            texto = texto,
            origen = origen
        )
        _avisos.value = listOf(aviso) + _avisos.value
        return aviso
    }

    fun agregarAviso(titulo: String, texto: String, origen: OrigenAviso): Aviso {
        return registrarAviso(titulo, texto, origen)
    }
}
