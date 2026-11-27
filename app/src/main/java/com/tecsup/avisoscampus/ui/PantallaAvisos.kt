package com.tecsup.avisoscampus.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tecsup.avisoscampus.notificacion.Notificador
import com.tecsup.avisoscampus.ui.screens.PantallaAjustes
import com.tecsup.avisoscampus.ui.screens.PantallaHistorial
import com.tecsup.avisoscampus.ui.screens.PantallaPrincipal
import com.tecsup.avisoscampus.ui.theme.AzulProfundo
import com.tecsup.avisoscampus.ui.theme.FondoGeneral
import com.tecsup.avisoscampus.viewmodel.AvisosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAvisos(
    modifier: Modifier = Modifier,
    viewModel: AvisosViewModel = viewModel()
) {
    val context = LocalContext.current
    val estadoPermiso by viewModel.estadoPermiso.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val faltan by viewModel.faltan.collectAsState()
    val escuchandoAvion by viewModel.escuchandoAvion.collectAsState()
    val avisos by viewModel.avisos.collectAsState()

    var pantallaSeleccionada by rememberSaveable { mutableIntStateOf(0) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (Notificador.tienePermiso(context)) {
                    viewModel.permisoRespondido(concedido = true)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.eventos.collect { aviso ->
            val exito = Notificador.mostrar(context, aviso)
            if (!exito) {
                viewModel.noSePudoMostrar()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "AvisosCampus",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulProfundo,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = pantallaSeleccionada == 0,
                    onClick = { pantallaSeleccionada = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Principal") },
                    label = { Text("Principal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AzulProfundo,
                        selectedTextColor = AzulProfundo,
                        indicatorColor = Color(0xFFE2E8F0)
                    )
                )
                NavigationBarItem(
                    selected = pantallaSeleccionada == 1,
                    onClick = { pantallaSeleccionada = 1 },
                    icon = { Icon(Icons.Default.List, contentDescription = "Historial") },
                    label = { Text("Historial", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AzulProfundo,
                        selectedTextColor = AzulProfundo,
                        indicatorColor = Color(0xFFE2E8F0)
                    )
                )
                NavigationBarItem(
                    selected = pantallaSeleccionada == 2,
                    onClick = { pantallaSeleccionada = 2 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Ajustes") },
                    label = { Text("Ajustes", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AzulProfundo,
                        selectedTextColor = AzulProfundo,
                        indicatorColor = Color(0xFFE2E8F0)
                    )
                )
            }
        },
        containerColor = FondoGeneral,
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (pantallaSeleccionada) {
                0 -> PantallaPrincipal(
                    estadoPermiso = estadoPermiso,
                    mensaje = mensaje,
                    faltan = faltan,
                    escuchandoAvion = escuchandoAvion,
                    onPermisoRespuesta = { concedido ->
                        viewModel.permisoRespondido(concedido)
                    },
                    onMostrarAvisoClick = { viewModel.avisarAhora() },
                    onRecordarClick = { viewModel.recordarEn(10) },
                    onCancelarClick = { viewModel.cancelarRecordatorio() },
                    onCambiarEscucha = { viewModel.cambiarEscucha(it) },
                    onModoAvionCambiado = { activo -> viewModel.alCambiarModoAvion(activo) }
                )

                1 -> PantallaHistorial(
                    avisos = avisos,
                    onEliminarAviso = { id -> viewModel.eliminarAviso(id) },
                    onLimpiarHistorial = { viewModel.limpiarHistorial() }
                )

                2 -> PantallaAjustes(
                    estadoPermiso = estadoPermiso
                )
            }
        }
    }
}
