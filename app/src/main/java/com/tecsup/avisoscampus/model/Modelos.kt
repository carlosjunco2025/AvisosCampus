package com.tecsup.avisoscampus.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class OrigenAviso(val texto: String) {
    BOTON("Botón"),
    ALARMA("Alarma"),
    WORKER("Worker"),
    RECORDATORIO("Recordatorio"),
    MODO_AVION("Modo avión")
}

data class Aviso(
    val id: Int,
    val titulo: String,
    val texto: String,
    val origen: OrigenAviso,
    val hora: String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
)
