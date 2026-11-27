package com.tecsup.avisoscampus.model

enum class OrigenAviso {
    BOTON,
    ALARMA,
    WORKER,
    RECORDATORIO,
    MODO_AVION
}

data class Aviso(
    val id: Int,
    val titulo: String,
    val texto: String,
    val origen: OrigenAviso
)
