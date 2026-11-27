package com.tecsup.avisoscampus.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.avisoscampus.notificacion.Notificador
import com.tecsup.avisoscampus.ui.theme.AzulProfundo
import com.tecsup.avisoscampus.ui.theme.BordeSutil
import com.tecsup.avisoscampus.ui.theme.RojoError
import com.tecsup.avisoscampus.ui.theme.RojoErrorFondo
import com.tecsup.avisoscampus.ui.theme.TealSecundario
import com.tecsup.avisoscampus.ui.theme.VerdeExito
import com.tecsup.avisoscampus.ui.theme.VerdeExitoFondo
import com.tecsup.avisoscampus.viewmodel.EstadoPermiso

@Composable
fun PantallaAjustes(
    estadoPermiso: EstadoPermiso,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Resumen del Canal de Notificaciones
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BordeSutil),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Canal de notificaciones",
                    style = MaterialTheme.typography.titleMedium,
                    color = AzulProfundo,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilaInfoCanal(etiqueta = "ID del canal:", valor = Notificador.CANAL)
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    FilaInfoCanal(etiqueta = "Nombre:", valor = "Avisos")
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    FilaInfoCanal(etiqueta = "Importancia:", valor = "Predeterminada (DEFAULT)")
                }
            }
        }

        // 2. Estado del Permiso y Botón Ajustes del Sistema
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BordeSutil),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Estado de permisos",
                    style = MaterialTheme.typography.titleMedium,
                    color = AzulProfundo,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Permiso POST_NOTIFICATIONS:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF334155),
                        fontWeight = FontWeight.SemiBold
                    )

                    val (fondoBadge, textoBadge) = when (estadoPermiso) {
                        EstadoPermiso.SIN_PEDIR -> Color(0xFFF1F5F9) to Color(0xFF475569)
                        EstadoPermiso.CONCEDIDO -> VerdeExitoFondo to VerdeExito
                        EstadoPermiso.DENEGADO -> RojoErrorFondo to RojoError
                    }

                    Box(
                        modifier = Modifier
                            .background(fondoBadge, shape = RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = estadoPermiso.etiqueta,
                            color = textoBadge,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            val fallbackIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                            try {
                                context.startActivity(fallbackIntent)
                            } catch (_: Exception) {}
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulProfundo),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Abrir ajustes del sistema", color = Color.White)
                }
            }
        }

        // 3. Guía rápida de uso
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BordeSutil),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Guía rápida de uso",
                    style = MaterialTheme.typography.titleMedium,
                    color = AzulProfundo,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                ItemGuia(
                    numero = "1",
                    titulo = "Solicitar permisos",
                    descripcion = "Asegúrate de permitir las notificaciones desde la pantalla Principal para recibir alertas en la barra del sistema."
                )
                Spacer(modifier = Modifier.height(12.dp))
                ItemGuia(
                    numero = "2",
                    titulo = "Avisos e Historial",
                    descripcion = "Haz clic en 'Mostrar aviso' para enviar una alerta inmediata. Todos los eventos se guardan automáticamente en el Historial."
                )
                Spacer(modifier = Modifier.height(12.dp))
                ItemGuia(
                    numero = "3",
                    titulo = "Recordatorios",
                    descripcion = "Presiona 'Recordar en 10 s' para ver la cuenta regresiva en vivo y recibir una notificación cuando el contador finalice."
                )
                Spacer(modifier = Modifier.height(12.dp))
                ItemGuia(
                    numero = "4",
                    titulo = "Modo Avión",
                    descripcion = "Activa el switch 'Escuchar el modo avión'. Cada vez que cambies el estado de conectividad en el teléfono, se registrará un aviso."
                )
            }
        }
    }
}

@Composable
private fun FilaInfoCanal(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF64748B)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
    }
}

@Composable
private fun ItemGuia(numero: String, titulo: String, descripcion: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .background(TealSecundario, shape = RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = numero,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Column {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
            )
        }
    }
}
