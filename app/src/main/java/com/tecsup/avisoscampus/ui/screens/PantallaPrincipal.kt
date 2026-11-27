package com.tecsup.avisoscampus.ui.screens

import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.tecsup.avisoscampus.receiver.ModoAvionReceiver
import com.tecsup.avisoscampus.ui.theme.AzulProfundo
import com.tecsup.avisoscampus.ui.theme.BordeSutil
import com.tecsup.avisoscampus.ui.theme.RojoError
import com.tecsup.avisoscampus.ui.theme.RojoErrorFondo
import com.tecsup.avisoscampus.ui.theme.TealSecundario
import com.tecsup.avisoscampus.ui.theme.VerdeExito
import com.tecsup.avisoscampus.ui.theme.VerdeExitoFondo
import com.tecsup.avisoscampus.viewmodel.EstadoPermiso

@Composable
fun PantallaPrincipal(
    estadoPermiso: EstadoPermiso,
    mensaje: String?,
    faltan: Int?,
    escuchandoAvion: Boolean,
    onPermisoRespuesta: (Boolean) -> Unit,
    onMostrarAvisoClick: () -> Unit,
    onRecordarClick: () -> Unit,
    onCancelarClick: () -> Unit,
    onCambiarEscucha: (Boolean) -> Unit,
    onModoAvionCambiado: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { esConcedido ->
        onPermisoRespuesta(esConcedido)
    }

    DisposableEffect(escuchandoAvion) {
        if (escuchandoAvion) {
            val receptor = ModoAvionReceiver { activo ->
                onModoAvionCambiado(activo)
            }
            val filter = IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            ContextCompat.registerReceiver(
                context,
                receptor,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
            onDispose {
                try {
                    context.unregisterReceiver(receptor)
                } catch (_: Exception) {}
            }
        } else {
            onDispose { }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Tarjeta de Permiso de notificaciones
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
                    text = "Permiso de notificaciones",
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
                        text = "Estado:",
                        style = MaterialTheme.typography.bodyMedium,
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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onPermisoRespuesta(true)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AzulProfundo),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("Permitir notificaciones", color = Color.White)
                    }

                    OutlinedButton(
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
                        border = BorderStroke(1.dp, AzulProfundo),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("Abrir ajustes", color = AzulProfundo)
                    }
                }

                if (mensaje != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RojoErrorFondo, shape = RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = mensaje,
                            color = RojoError,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // 2. Tarjeta de Avisos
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
                    text = "Avisos instantáneos",
                    style = MaterialTheme.typography.titleMedium,
                    color = AzulProfundo,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Genera un aviso de prueba de forma directa para verificar las notificaciones.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onMostrarAvisoClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AzulProfundo),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Mostrar aviso", color = Color.White)
                }
            }
        }

        // 3. Tarjeta de Recordatorio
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
                    text = "Recordatorio temporizado",
                    style = MaterialTheme.typography.titleMedium,
                    color = AzulProfundo,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Programa una notificación automática con un temporizador de 10 segundos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRecordarClick,
                        enabled = faltan == null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulProfundo,
                            disabledContainerColor = Color(0xFFCBD5E1)
                        ),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("Recordar en 10 s", color = Color.White)
                    }

                    OutlinedButton(
                        onClick = onCancelarClick,
                        enabled = faltan != null,
                        border = BorderStroke(
                            1.dp,
                            if (faltan != null) AzulProfundo else Color(0xFFCBD5E1)
                        ),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Cancelar",
                            color = if (faltan != null) AzulProfundo else Color(0xFF94A3B8)
                        )
                    }
                }

                if (faltan != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Faltan $faltan s",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = TealSecundario
                    )
                }
            }
        }

        // 4. Tarjeta de Receptor de anuncios
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BordeSutil),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = "Receptor de anuncios",
                        style = MaterialTheme.typography.titleMedium,
                        color = AzulProfundo,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Escuchar el modo avión (activa o desactiva el modo avión del celular)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B)
                    )
                }
                Switch(
                    checked = escuchandoAvion,
                    onCheckedChange = onCambiarEscucha,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = TealSecundario
                    )
                )
            }
        }
    }
}
