package com.example.movilbelmonte.view

import android.annotation.SuppressLint
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.example.movilbelmonte.R
import com.example.movilbelmonte.model.SolicitudResponse
import com.example.movilbelmonte.model.ViajeResponse
import com.example.movilbelmonte.viewmodel.ConductorUiState
import com.example.movilbelmonte.viewmodel.ConductorViewModel
import java.io.File
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@Composable
fun ConductorScreen(
    conductorId: Long,
    nombreUsuario: String,
    conductorViewModel: ConductorViewModel,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by conductorViewModel.uiState.collectAsState()
    var mostrarDialogoFiltros by remember { mutableStateOf(false) }

    LaunchedEffect(conductorId) {
        conductorViewModel.cargarDatos(conductorId)
    }

    val solicitudMapa = uiState.solicitudEnMapa
    val tieneViajeActivoSinIniciar = uiState.viajes.any { it.estadoId == 1L } &&
        uiState.viajes.none { it.estadoId == 2L }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                solicitudMapa != null -> {
                    VisorRutaConductorMapa(
                        solicitud = solicitudMapa,
                        onSalir = { conductorViewModel.cerrarMapaRuta() }
                    )
                }

                uiState.mostrandoEscanerQr -> {
                    VisorEscanerQrConductor(
                        onQrDetectado = { contenido ->
                            conductorViewModel.confirmarRecogidaPorQr(conductorId, contenido)
                        },
                        onErrorLectura = { mensaje ->
                            conductorViewModel.registrarErrorQr(mensaje)
                        },
                        onSalir = { conductorViewModel.cerrarEscanerQr() }
                    )
                }

                uiState.mostrandoBusquedaViajes -> {
                    VistaBuscarViajesConductor(
                        conductorId = conductorId,
                        uiState = uiState,
                        conductorViewModel = conductorViewModel
                    )
                }

                else -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Conductor",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = nombreUsuario,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedIconButton(
                                    onClick = { conductorViewModel.cargarDatos(conductorId) },
                                    enabled = !uiState.cargando,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_refresh),
                                        contentDescription = "Actualizar datos",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                OutlinedButton(
                                    onClick = onCerrarSesion,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Cerrar Sesión")
                                }
                            }
                        }
                    }

                    if (uiState.cargando) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    if (uiState.mensajeError != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = uiState.mensajeError ?: "",
                                modifier = Modifier.padding(12.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    if (uiState.mensajeExito != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = uiState.mensajeExito ?: "",
                                modifier = Modifier.padding(12.dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    if (uiState.revisionPendiente && !uiState.perfilHabilitado) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Solicitud en revisión por administración",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Tu cuenta de conductor fue creada y está pendiente de que un administrador te apruebe y asigne un vehículo activo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = { conductorViewModel.cargarDatos(conductorId) },
                                    enabled = !uiState.cargando,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Comprobar aprobación")
                                }
                            }
                        }
                    }

                    if (uiState.perfilHabilitado) {
                        TarjetaEstadoYVehiculo(
                            uiState = uiState,
                            onCambiarDisponibilidad = { nuevo ->
                                conductorViewModel.cambiarDisponibilidad(conductorId, nuevo)
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (tieneViajeActivoSinIniciar) {
                                OutlinedButton(
                                    onClick = { conductorViewModel.abrirBusquedaViajes() },
                                    enabled = !uiState.cargando && !uiState.vehiculoDeBaja,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Buscar viajes")
                                }

                                Button(
                                    onClick = { conductorViewModel.abrirEscanerQr() },
                                    enabled = !uiState.cargando && !uiState.vehiculoDeBaja,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_qr_code),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Escanear QR")
                                }
                            } else {
                                Button(
                                    onClick = { conductorViewModel.abrirBusquedaViajes() },
                                    enabled = !uiState.cargando && !uiState.vehiculoDeBaja,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Buscar viajes")
                                }
                            }
                        }

                        val activosCount = uiState.viajes.count { it.estadoId == 1L || it.estadoId == 2L }
                        val historialCount = uiState.viajes.count { it.estadoId == 3L }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BotonPestanaConductor(
                                texto = "Mis próximos viajes ($activosCount)",
                                seleccionado = uiState.pestanaSeleccionada == 0,
                                onClick = { conductorViewModel.cambiarPestana(0) },
                                modifier = Modifier.weight(1f)
                            )

                            BotonPestanaConductor(
                                texto = "Historial ($historialCount)",
                                seleccionado = uiState.pestanaSeleccionada == 1,
                                onClick = { conductorViewModel.cambiarPestana(1) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (uiState.pestanaSeleccionada == 0) {
                            VistaProximosViajesConductor(
                                conductorId = conductorId,
                                uiState = uiState,
                                conductorViewModel = conductorViewModel
                            )
                        } else {
                            VistaHistorialConductor(
                                conductorId = conductorId,
                                uiState = uiState,
                                conductorViewModel = conductorViewModel,
                                onAbrirFiltros = { mostrarDialogoFiltros = true }
                            )
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoFiltros) {
        DialogoFiltrosHistorialConductor(
            soloHoyInicial = uiState.filtroHistorialSoloHoy,
            textoInicial = uiState.filtroHistorialTexto,
            onAplicar = { soloHoy, texto ->
                conductorViewModel.actualizarFiltrosHistorial(soloHoy, texto)
                mostrarDialogoFiltros = false
            },
            onLimpiar = {
                conductorViewModel.limpiarFiltrosHistorial()
                mostrarDialogoFiltros = false
            },
            onCerrar = { mostrarDialogoFiltros = false }
        )
    }
}

@Composable
private fun VistaBuscarViajesConductor(
    conductorId: Long,
    uiState: ConductorUiState,
    conductorViewModel: ConductorViewModel
) {
    BackHandler {
        conductorViewModel.cerrarBusquedaViajes()
    }

    val ahora = LocalDateTime.now()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Buscar viajes",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Viajes solicitados sin conductor (${uiState.solicitudesSinConductor.size})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedIconButton(
                        onClick = { conductorViewModel.cargarViajesSinConductor() },
                        enabled = !uiState.cargando,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_refresh),
                            contentDescription = "Actualizar viajes disponibles",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = { conductorViewModel.cerrarBusquedaViajes() },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Volver")
                    }
                }
            }
        }

        if (uiState.cargando) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        if (uiState.mensajeError != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    text = uiState.mensajeError,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (uiState.solicitudesSinConductor.isEmpty() && !uiState.cargando) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Text(
                    text = "No hay viajes solicitados sin conductor en este momento.",
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.solicitudesSinConductor, key = { it.id }) { solicitud ->
                    val minutos = Duration.between(
                        ahora,
                        LocalDateTime.of(solicitud.fecha, solicitud.hora)
                    ).toMinutes()

                    SolicitudDisponibleConductorCard(
                        solicitud = solicitud,
                        minutosRestantes = minutos,
                        habilitado = !uiState.cargando && !uiState.vehiculoDeBaja,
                        onVerMapa = { conductorViewModel.verRutaEnMapa(solicitud) },
                        onTomarViaje = {
                            conductorViewModel.tomarViaje(conductorId, solicitud.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SolicitudDisponibleConductorCard(
    solicitud: SolicitudResponse,
    minutosRestantes: Long,
    habilitado: Boolean,
    onVerMapa: () -> Unit,
    onTomarViaje: () -> Unit
) {
    val esUrgente = minutosRestantes <= 45
    val textoInsignia = when {
        minutosRestantes < 0 -> "Tiempo cumplido (${-minutosRestantes} min)"
        minutosRestantes == 0L -> "Inicia ahora"
        minutosRestantes <= 45 -> "Urgente: en $minutosRestantes min"
        minutosRestantes < 120 -> "En $minutosRestantes min"
        else -> "Disponible"
    }

    val colorInsignia = if (esUrgente) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val textoColorInsignia = if (esUrgente) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Viaje #${solicitud.id}",
                    style = MaterialTheme.typography.titleSmall
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colorInsignia
                ) {
                    Text(
                        text = textoInsignia,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = textoColorInsignia
                    )
                }
            }

            Text(
                text = "Programado: ${solicitud.fecha}  |  ${solicitud.hora}",
                style = MaterialTheme.typography.bodyMedium
            )

            val telefono = solicitud.pasajero?.telefono
            val infoPasajero = if (telefono.isNullOrBlank()) {
                solicitud.pasajero?.nombre ?: "-"
            } else {
                "${solicitud.pasajero?.nombre ?: "-"} ($telefono)"
            }

            Text(
                text = "Pasajero: $infoPasajero",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Origen: ${solicitud.origen?.calle ?: "-"} (${solicitud.origen?.comunaNombre ?: ""})",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Destino: ${solicitud.destino?.calle ?: "-"} (${solicitud.destino?.comunaNombre ?: ""})",
                style = MaterialTheme.typography.bodySmall
            )

            if (!solicitud.numeroVuelo.isNullOrBlank()) {
                Text(
                    text = "Vuelo: ${solicitud.numeroVuelo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!solicitud.observaciones.isNullOrBlank()) {
                Text(
                    text = "Observación: ${solicitud.observaciones}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onVerMapa,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ver en mapa")
                }

                Button(
                    onClick = onTomarViaje,
                    enabled = habilitado,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Tomar viaje")
                }
            }
        }
    }
}

@Composable
private fun TarjetaEstadoYVehiculo(
    uiState: ConductorUiState,
    onCambiarDisponibilidad: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val textoUnidad = if (uiState.vehiculoPatente.isNotBlank()) {
                        "${uiState.vehiculoPatente} — ${uiState.vehiculoModelo}".trimEnd(' ', '—')
                    } else {
                        "Sin unidad"
                    }
                    Text(
                        text = "Vehículo: $textoUnidad",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = if (uiState.disponible) {
                            "Disponible para nuevos despachos"
                        } else {
                            "En servicio / No disponible"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = uiState.disponible,
                    onCheckedChange = onCambiarDisponibilidad,
                    enabled = !uiState.cargando && !uiState.vehiculoDeBaja
                )
            }

            if (uiState.vehiculoDeBaja) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = "Atención: tu vehículo asignado figura dado de baja por administración.",
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun BotonPestanaConductor(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (seleccionado) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = modifier
        ) {
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = modifier
        ) {
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun VistaProximosViajesConductor(
    conductorId: Long,
    uiState: ConductorUiState,
    conductorViewModel: ConductorViewModel
) {
    val ahora = LocalDateTime.now()
    val viajeEnCurso = uiState.viajes.firstOrNull { it.estadoId == 2L }
    val viajesAsignados = uiState.viajes
        .filter { it.estadoId == 1L }
        .sortedWith(
            compareBy<ViajeResponse> { it.solicitud?.fecha ?: LocalDate.MAX }
                .thenBy { it.solicitud?.hora }
        )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (viajeEnCurso != null) {
            item {
                Text(
                    text = "Viaje en curso",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            item {
                ViajeConductorCard(
                    viaje = viajeEnCurso,
                    minutosRestantes = null,
                    destacadoEnCurso = true,
                    puedeEscanearQr = false,
                    habilitado = !uiState.cargando,
                    onVerMapa = { conductorViewModel.verRutaEnMapa(viajeEnCurso.solicitud) },
                    onEscanearQr = {},
                    onFinalizar = { conductorViewModel.finalizarViaje(conductorId, viajeEnCurso.id) }
                )
            }
        }

        item {
            Text(
                text = "Cola de viajes asignados (${viajesAsignados.size})",
                style = MaterialTheme.typography.titleSmall
            )
        }

        if (viajesAsignados.isEmpty() && !uiState.cargando) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    val textoVacio = if (viajeEnCurso != null) {
                        "No tienes más viajes pendientes después del viaje actual."
                    } else {
                        "No tienes viajes asignados en este momento."
                    }
                    Text(
                        text = textoVacio,
                        modifier = Modifier.padding(20.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(viajesAsignados, key = { it.id }) { viaje ->
                val minutos = if (viaje.solicitud != null) {
                    Duration.between(
                        ahora,
                        LocalDateTime.of(viaje.solicitud.fecha, viaje.solicitud.hora)
                    ).toMinutes()
                } else {
                    null
                }

                ViajeConductorCard(
                    viaje = viaje,
                    minutosRestantes = minutos,
                    destacadoEnCurso = false,
                    puedeEscanearQr = viajeEnCurso == null && !uiState.vehiculoDeBaja,
                    habilitado = !uiState.cargando,
                    onVerMapa = { conductorViewModel.verRutaEnMapa(viaje.solicitud) },
                    onEscanearQr = { conductorViewModel.abrirEscanerQr() },
                    onFinalizar = {}
                )
            }
        }
    }
}

@Composable
private fun VistaHistorialConductor(
    conductorId: Long,
    uiState: ConductorUiState,
    conductorViewModel: ConductorViewModel,
    onAbrirFiltros: () -> Unit
) {
    val hoy = LocalDate.now()
    val todosFinalizados = uiState.viajes
        .filter { it.estadoId == 3L }
        .sortedByDescending { it.horaFinReal ?: it.fechaAsignacion }

    val completadosHoy = todosFinalizados.count { viaje ->
        viaje.horaFinReal?.toLocalDate() == hoy || viaje.solicitud?.fecha == hoy
    }

    val hayFiltro = uiState.filtroHistorialSoloHoy || uiState.filtroHistorialTexto.isNotBlank()

    val filtrados = remember(
        todosFinalizados,
        uiState.filtroHistorialSoloHoy,
        uiState.filtroHistorialTexto
    ) {
        todosFinalizados.filter { viaje ->
            val sol = viaje.solicitud
            val cumpleHoy = !uiState.filtroHistorialSoloHoy ||
                viaje.horaFinReal?.toLocalDate() == hoy ||
                sol?.fecha == hoy

            val txt = uiState.filtroHistorialTexto
            val cumpleTexto = txt.isBlank() ||
                (sol?.pasajero?.nombre?.contains(txt, ignoreCase = true) == true) ||
                (sol?.origen?.calle?.contains(txt, ignoreCase = true) == true) ||
                (sol?.destino?.calle?.contains(txt, ignoreCase = true) == true) ||
                (sol?.origen?.comunaNombre?.contains(txt, ignoreCase = true) == true) ||
                (sol?.destino?.comunaNombre?.contains(txt, ignoreCase = true) == true)

            cumpleHoy && cumpleTexto
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = completadosHoy.toString(),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Completados hoy",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = todosFinalizados.size.toString(),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Total histórico",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Viajes finalizados",
                    style = MaterialTheme.typography.titleSmall
                )
                if (hayFiltro) {
                    Text(
                        text = "Mostrando ${filtrados.size} de ${todosFinalizados.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hayFiltro) {
                    FilledTonalIconButton(
                        onClick = onAbrirFiltros,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_filter_list),
                            contentDescription = "Filtrar historial",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    OutlinedIconButton(
                        onClick = onAbrirFiltros,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_filter_list),
                            contentDescription = "Filtrar historial",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                OutlinedIconButton(
                    onClick = { conductorViewModel.cargarDatos(conductorId) },
                    enabled = !uiState.cargando,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_refresh),
                        contentDescription = "Actualizar historial",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (filtrados.isEmpty() && !uiState.cargando) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                val texto = if (todosFinalizados.isEmpty()) {
                    "Aún no registras viajes finalizados."
                } else {
                    "Ningún viaje finalizado coincide con el filtro."
                }
                Text(
                    text = texto,
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtrados, key = { it.id }) { viaje ->
                    ViajeConductorCard(
                        viaje = viaje,
                        minutosRestantes = null,
                        destacadoEnCurso = false,
                        puedeEscanearQr = false,
                        habilitado = !uiState.cargando,
                        onVerMapa = { conductorViewModel.verRutaEnMapa(viaje.solicitud) },
                        onEscanearQr = {},
                        onFinalizar = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun ViajeConductorCard(
    viaje: ViajeResponse,
    minutosRestantes: Long?,
    destacadoEnCurso: Boolean,
    puedeEscanearQr: Boolean,
    habilitado: Boolean,
    onVerMapa: () -> Unit,
    onEscanearQr: () -> Unit,
    onFinalizar: () -> Unit
) {
    val solicitud = viaje.solicitud
    val esUrgente = minutosRestantes != null && minutosRestantes <= 45

    val textoInsignia = when {
        viaje.estadoId == 2L -> "En curso"
        viaje.estadoId == 3L -> "Finalizado"
        minutosRestantes == null -> viaje.estadoNombre ?: "Asignado"
        minutosRestantes < 0 -> "Tiempo cumplido (${-minutosRestantes} min)"
        minutosRestantes == 0L -> "Inicia ahora"
        minutosRestantes <= 45 -> "Urgente: en $minutosRestantes min"
        minutosRestantes < 120 -> "En $minutosRestantes min"
        else -> "Asignado"
    }

    val colorInsignia = if (esUrgente) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val textoColorInsignia = if (esUrgente) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    val contenedorCard = if (destacadoEnCurso) {
        MaterialTheme.colorScheme.surfaceContainerHigh
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = contenedorCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Viaje #${viaje.solicitudId}",
                    style = MaterialTheme.typography.titleSmall
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colorInsignia
                ) {
                    Text(
                        text = textoInsignia,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = textoColorInsignia
                    )
                }
            }

            if (solicitud != null) {
                Text(
                    text = "Programado: ${solicitud.fecha}  |  ${solicitud.hora}",
                    style = MaterialTheme.typography.bodyMedium
                )

                val telefono = solicitud.pasajero?.telefono
                val infoPasajero = if (telefono.isNullOrBlank()) {
                    solicitud.pasajero?.nombre ?: "-"
                } else {
                    "${solicitud.pasajero?.nombre ?: "-"} ($telefono)"
                }

                Text(
                    text = "Pasajero: $infoPasajero",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "Origen: ${solicitud.origen?.calle ?: "-"} (${solicitud.origen?.comunaNombre ?: ""})",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "Destino: ${solicitud.destino?.calle ?: "-"} (${solicitud.destino?.comunaNombre ?: ""})",
                    style = MaterialTheme.typography.bodySmall
                )

                if (!solicitud.numeroVuelo.isNullOrBlank()) {
                    Text(
                        text = "Vuelo: ${solicitud.numeroVuelo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!solicitud.observaciones.isNullOrBlank()) {
                    Text(
                        text = "Observación: ${solicitud.observaciones}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (viaje.horaInicioReal != null) {
                Text(
                    text = "Inicio real: ${viaje.horaInicioReal}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (viaje.horaFinReal != null) {
                Text(
                    text = "Fin real: ${viaje.horaFinReal}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onVerMapa,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ver en mapa")
                }

                if (viaje.estadoId == 1L && puedeEscanearQr) {
                    Button(
                        onClick = onEscanearQr,
                        enabled = habilitado,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Escanear QR")
                    }
                }

                if (viaje.estadoId == 2L) {
                    Button(
                        onClick = onFinalizar,
                        enabled = habilitado,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Finalizar Viaje")
                    }
                }
            }
        }
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun VisorRutaConductorMapa(
    solicitud: SolicitudResponse,
    onSalir: () -> Unit
) {
    BackHandler {
        onSalir()
    }

    val context = LocalContext.current
    val colorRutaArgb = MaterialTheme.colorScheme.primary.toArgb()
    val orig = solicitud.origen
    val dest = solicitud.destino

    val tieneCoordOrigen = orig != null && (orig.latitud != 0.0 || orig.longitud != 0.0)
    val tieneCoordDestino = dest != null && (dest.latitud != 0.0 || dest.longitud != 0.0)

    val centroInicial = when {
        tieneCoordOrigen && tieneCoordDestino -> GeoPoint(
            (orig!!.latitud + dest!!.latitud) / 2.0,
            (orig.longitud + dest.longitud) / 2.0
        )
        tieneCoordOrigen -> GeoPoint(orig!!.latitud, orig.longitud)
        tieneCoordDestino -> GeoPoint(dest!!.latitud, dest.longitud)
        else -> GeoPoint(-33.4489, -70.6693)
    }

    val mapView = remember(context, solicitud.id) {
        val prefs = context.getSharedPreferences("osmdroid_belmonte", Context.MODE_PRIVATE)
        val config = Configuration.getInstance()
        config.load(context, prefs)
        config.userAgentValue = "MovilBelmonte/1.0"
        config.osmdroidTileCache = File(context.cacheDir, "osm_tiles_v3")

        val fuenteMapa = XYTileSource(
            "OpenStreetMapMirror",
            0,
            19,
            256,
            ".png",
            arrayOf(
                "https://a.tile.openstreetmap.fr/osmfr/",
                "https://b.tile.openstreetmap.fr/osmfr/",
                "https://tile.openstreetmap.de/"
            )
        )

        MapView(context).apply {
            setTileSource(fuenteMapa)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(13.2)
            controller.setCenter(centroInicial)
            setOnTouchListener { vista, _ ->
                vista.parent?.requestDisallowInterceptTouchEvent(true)
                false
            }
        }
    }

    DisposableEffect(mapView, solicitud.id) {
        mapView.overlays.clear()

        if (tieneCoordOrigen && tieneCoordDestino) {
            val pOrigen = GeoPoint(orig!!.latitud, orig.longitud)
            val pDestino = GeoPoint(dest!!.latitud, dest.longitud)
            val linea = Polyline(mapView).apply {
                setPoints(listOf(pOrigen, pDestino))
                outlinePaint.color = colorRutaArgb
                outlinePaint.strokeWidth = 7f
            }
            mapView.overlays.add(linea)
        }

        if (tieneCoordOrigen) {
            val marcadorOrigen = Marker(mapView).apply {
                position = GeoPoint(orig!!.latitud, orig.longitud)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = "Origen: ${orig.calle}"
            }
            mapView.overlays.add(marcadorOrigen)
        }

        if (tieneCoordDestino) {
            val marcadorDestino = Marker(mapView).apply {
                position = GeoPoint(dest!!.latitud, dest.longitud)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = "Destino: ${dest.calle}"
            }
            mapView.overlays.add(marcadorDestino)
        }

        mapView.invalidate()
        mapView.onResume()

        onDispose {
            mapView.onPause()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ruta del Viaje #${solicitud.id}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${orig?.calle ?: "-"} -> ${dest?.calle ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onSalir,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Salir")
                }
            }
        }

        if (!tieneCoordOrigen && !tieneCoordDestino) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "Este viaje fue registrado manualmente sin coordenadas en el mapa; guíate por las direcciones escritas arriba.",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        AndroidView(
            factory = { mapView },
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
        )
    }
}

@Composable
private fun DialogoFiltrosHistorialConductor(
    soloHoyInicial: Boolean,
    textoInicial: String,
    onAplicar: (Boolean, String) -> Unit,
    onLimpiar: () -> Unit,
    onCerrar: () -> Unit
) {
    var soloHoy by remember { mutableStateOf(soloHoyInicial) }
    var texto by remember { mutableStateOf(textoInicial) }

    Dialog(onDismissRequest = onCerrar) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Filtrar historial",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Fecha",
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BotonPestanaConductor(
                        texto = "Todas",
                        seleccionado = !soloHoy,
                        onClick = { soloHoy = false },
                        modifier = Modifier.weight(1f)
                    )
                    BotonPestanaConductor(
                        texto = "Solo hoy",
                        seleccionado = soloHoy,
                        onClick = { soloHoy = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("Pasajero, dirección o comuna") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onLimpiar,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Limpiar")
                    }

                    Button(
                        onClick = { onAplicar(soloHoy, texto) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Aplicar")
                    }
                }
            }
        }
    }
}
