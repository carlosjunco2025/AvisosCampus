package com.tecsup.avisoscampus.model

enum class OrigenAviso {
    BOTON,
    ALARMA,
    WORKER
}

data class Aviso(
    val id: Int,
    val titulo: String,
    val texto: String,
    val origen: OrigenAviso
)
