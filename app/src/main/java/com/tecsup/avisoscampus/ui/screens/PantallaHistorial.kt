package com.tecsup.avisoscampus.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecsup.avisoscampus.model.Aviso
import com.tecsup.avisoscampus.ui.HistorialAvisos

@Composable
fun PantallaHistorial(
    avisos: List<Aviso>,
    onEliminarAviso: (Int) -> Unit,
    onLimpiarHistorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        HistorialAvisos(
            avisos = avisos,
            onEliminarAviso = onEliminarAviso,
            onLimpiarHistorial = onLimpiarHistorial
        )
    }
}
