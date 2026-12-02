package com.example.movilbelmonte.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.movilbelmonte.R
import com.example.movilbelmonte.model.SolicitudResponse
import com.example.movilbelmonte.model.Usuario
import com.example.movilbelmonte.model.VehiculoResponse
import com.example.movilbelmonte.model.ViajeResponse
import com.example.movilbelmonte.viewmodel.AdminUiState
import com.example.movilbelmonte.viewmodel.AdminViewModel
import java.time.Duration
import java.time.LocalDateTime

@Composable
fun AdminScreen(
    adminId: Long,
    nombreUsuario: String,
    adminViewModel: AdminViewModel,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by adminViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        adminViewModel.cargarDatos()
    }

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
                            text = "Administración",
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
                            onClick = { adminViewModel.cargarDatos() },
                            enabled = !uiState.cargando,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_refresh),
                                contentDescription = "Actualizar panel",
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BotonSelectorAdmin(
                    texto = "Viajes en espera",
                    seleccionado = uiState.pestanaSeleccionada == 0,
                    onClick = { adminViewModel.cambiarPestana(0) },
                    modifier = Modifier.weight(1f)
                )

                BotonSelectorAdmin(
                    texto = "Flota y choferes",
                    seleccionado = uiState.pestanaSeleccionada == 1,
                    onClick = { adminViewModel.cambiarPestana(1) },
                    modifier = Modifier.weight(1f)
                )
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

            if (uiState.pestanaSeleccionada == 0) {
                VistaViajesEnEspera(
                    adminId = adminId,
                    uiState = uiState,
                    adminViewModel = adminViewModel
                )
            } else {
                VistaFlotaYChoferes(
                    uiState = uiState,
                    adminViewModel = adminViewModel
                )
            }
        }
    }
}

@Composable
private fun BotonSelectorAdmin(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (seleccionado) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = modifier
        ) {
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = modifier
        ) {
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun VistaViajesEnEspera(
    adminId: Long,
    uiState: AdminUiState,
    adminViewModel: AdminViewModel
) {
    val ahora = LocalDateTime.now()

    val cantidadUrgentes = uiState.solicitudesPendientes.count { solicitud ->
        val minutos = Duration.between(ahora, LocalDateTime.of(solicitud.fecha, solicitud.hora)).toMinutes()
        minutos <= 45
    }
    val viajesEnCurso = uiState.viajes.count { it.estadoId == 2L }

    val opcionesConductores = uiState.conductoresDisponibles.map { conductor ->
        val patenteLimpia = (conductor.vehiculoPatente ?: "Sin patente")
            .removeSuffix(AdminViewModel.SUFIJO_BAJA)
        conductor.id to "Conductor #${conductor.id} - $patenteLimpia"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ResumenOperativoAdmin(
                urgentes = cantidadUrgentes,
                enEspera = uiState.solicitudesPendientes.size,
                enCurso = viajesEnCurso,
                choferesLibres = uiState.conductoresDisponibles.size
            )
        }

        if (uiState.viajeHistorialId != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Historial del Viaje #${uiState.viajeHistorialId}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        if (uiState.historialViaje.isEmpty()) {
                            Text(
                                text = "Sin registros de historial.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            uiState.historialViaje.forEach { h ->
                                val cambio = if (h.estadoAnteriorNombre != null) {
                                    "${h.estadoAnteriorNombre} -> ${h.estadoNuevoNombre ?: ""}"
                                } else {
                                    h.estadoNuevoNombre ?: "Estado ${h.estadoNuevoId}"
                                }
                                Text(
                                    text = "${h.fechaHora} | $cambio | ${h.detalle ?: ""}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        OutlinedButton(
                            onClick = { adminViewModel.cerrarHistorial() },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cerrar Historial")
                        }
                    }
                }
            }
        }

        item {
            Column {
                Text(
                    text = "Viajes sin conductor (${uiState.solicitudesPendientes.size})",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Ordenados desde el más próximo a iniciar",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (uiState.solicitudesPendientes.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = "No hay viajes en espera de conductor.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(uiState.solicitudesPendientes, key = { "sol_${it.id}" }) { solicitud ->
                val minutosRestantes = Duration.between(
                    ahora,
                    LocalDateTime.of(solicitud.fecha, solicitud.hora)
                ).toMinutes()

                TarjetaViajeEnEspera(
                    solicitud = solicitud,
                    minutosRestantes = minutosRestantes,
                    opcionesConductores = opcionesConductores,
                    habilitado = !uiState.cargando,
                    onAsignar = { conductorId ->
                        adminViewModel.asignarConductor(solicitud.id, conductorId, adminId)
                    },
                    onCancelar = {
                        adminViewModel.cancelarSolicitudEnEspera(solicitud.id)
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Viajes asignados y en seguimiento (${uiState.viajes.size})",
                style = MaterialTheme.typography.titleSmall
            )
        }

        if (uiState.viajes.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = "No hay viajes asignados todavía.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(uiState.viajes, key = { "viaje_${it.id}" }) { viaje ->
                TarjetaViajeAdmin(
                    viaje = viaje,
                    opcionesConductores = opcionesConductores,
                    habilitado = !uiState.cargando,
                    onReasignar = { nuevoConductorId ->
                        adminViewModel.reasignarConductor(viaje.id, nuevoConductorId, adminId)
                    },
                    onVerHistorial = {
                        adminViewModel.verHistorialViaje(viaje.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun ResumenOperativoAdmin(
    urgentes: Int,
    enEspera: Int,
    enCurso: Int,
    choferesLibres: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CasillaMetrica(
            titulo = "Urgentes",
            valor = urgentes.toString(),
            destacadoAlerta = urgentes > 0,
            modifier = Modifier.weight(1f)
        )
        CasillaMetrica(
            titulo = "En espera",
            valor = enEspera.toString(),
            destacadoAlerta = false,
            modifier = Modifier.weight(1f)
        )
        CasillaMetrica(
            titulo = "En curso",
            valor = enCurso.toString(),
            destacadoAlerta = false,
            modifier = Modifier.weight(1f)
        )
        CasillaMetrica(
            titulo = "Libres",
            valor = choferesLibres.toString(),
            destacadoAlerta = enEspera > 0 && choferesLibres == 0,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CasillaMetrica(
    titulo: String,
    valor: String,
    destacadoAlerta: Boolean,
    modifier: Modifier = Modifier
) {
    val colorFondo = if (destacadoAlerta) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val colorTexto = if (destacadoAlerta) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colorFondo
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.titleMedium,
                color = colorTexto
            )
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelSmall,
                color = colorTexto
            )
        }
    }
}

@Composable
private fun TarjetaViajeEnEspera(
    solicitud: SolicitudResponse,
    minutosRestantes: Long,
    opcionesConductores: List<Pair<Long, String>>,
    habilitado: Boolean,
    onAsignar: (Long) -> Unit,
    onCancelar: () -> Unit
) {
    var conductorElegidoId by remember(opcionesConductores) {
        mutableLongStateOf(opcionesConductores.firstOrNull()?.first ?: 0L)
    }

    val esUrgente = minutosRestantes <= 45
    val etiquetaTiempo = when {
        minutosRestantes < 0 -> "Tiempo cumplido (${-minutosRestantes} min)"
        minutosRestantes == 0L -> "Inicia ahora"
        minutosRestantes <= 45 -> "Urgente: en $minutosRestantes min"
        minutosRestantes < 120 -> "En $minutosRestantes min"
        else -> "Programado"
    }

    val fondoEtiqueta = if (esUrgente) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val textoEtiqueta = if (esUrgente) {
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
                    text = "Solicitud #${solicitud.id}",
                    style = MaterialTheme.typography.titleSmall
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = fondoEtiqueta
                ) {
                    Text(
                        text = etiquetaTiempo,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = textoEtiqueta
                    )
                }
            }

            Text(
                text = "Horario: ${solicitud.fecha}  |  ${solicitud.hora}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Pasajero: ${solicitud.pasajero?.nombre ?: "-"}",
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

            SelectorOpcion(
                titulo = "Conductor libre",
                opciones = opcionesConductores,
                seleccionadaId = conductorElegidoId,
                onSeleccionar = { conductorElegidoId = it }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCancelar,
                    enabled = habilitado,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancelar")
                }

                Button(
                    onClick = { onAsignar(conductorElegidoId) },
                    enabled = habilitado && opcionesConductores.isNotEmpty(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Asignar")
                }
            }
        }
    }
}

@Composable
private fun TarjetaViajeAdmin(
    viaje: ViajeResponse,
    opcionesConductores: List<Pair<Long, String>>,
    habilitado: Boolean,
    onReasignar: (Long) -> Unit,
    onVerHistorial: () -> Unit
) {
    var nuevoConductorId by remember(opcionesConductores) {
        mutableLongStateOf(opcionesConductores.firstOrNull()?.first ?: 0L)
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
                    text = "Viaje #${viaje.id} (Conductor #${viaje.conductorId})",
                    style = MaterialTheme.typography.titleSmall
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = viaje.estadoNombre ?: "Estado ${viaje.estadoId}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            if (viaje.solicitud != null) {
                Text(
                    text = "Pasajero: ${viaje.solicitud.pasajero?.nombre ?: "-"}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Ruta: ${viaje.solicitud.origen?.calle ?: "-"} -> ${viaje.solicitud.destino?.calle ?: "-"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (viaje.estadoId == 1L) {
                SelectorOpcion(
                    titulo = "Nuevo conductor",
                    opciones = opcionesConductores,
                    seleccionadaId = nuevoConductorId,
                    onSeleccionar = { nuevoConductorId = it }
                )

                Button(
                    onClick = { onReasignar(nuevoConductorId) },
                    enabled = habilitado && opcionesConductores.isNotEmpty(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reasignar")
                }
            }

            OutlinedButton(
                onClick = onVerHistorial,
                enabled = habilitado,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ver Historial")
            }
        }
    }
}

@Composable
private fun VistaFlotaYChoferes(
    uiState: AdminUiState,
    adminViewModel: AdminViewModel
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BotonSelectorAdmin(
                    texto = "Nuevos Conductores (${uiState.nuevosConductores.size})",
                    seleccionado = uiState.seccionFlotaSeleccionada == 0,
                    onClick = { adminViewModel.cambiarSeccionFlota(0) },
                    modifier = Modifier.weight(1f)
                )

                BotonSelectorAdmin(
                    texto = "Vehículos (${uiState.vehiculos.size})",
                    seleccionado = uiState.seccionFlotaSeleccionada == 1,
                    onClick = { adminViewModel.cambiarSeccionFlota(1) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (uiState.seccionFlotaSeleccionada == 0) {
            SeccionNuevosConductores(
                uiState = uiState,
                adminViewModel = adminViewModel
            )
        } else {
            SeccionVehiculos(
                uiState = uiState,
                adminViewModel = adminViewModel
            )
        }
    }
}

@Composable
private fun SeccionNuevosConductores(
    uiState: AdminUiState,
    adminViewModel: AdminViewModel
) {
    val vehiculosActivos = uiState.vehiculos.filter {
        !it.patente.endsWith(AdminViewModel.SUFIJO_BAJA)
    }
    val opcionesVehiculos = vehiculosActivos.map {
        it.id to "${it.patente} (${it.marcaNombre ?: ""} ${it.modeloNombre ?: ""})".trim()
    }

    if (uiState.nuevosConductores.isEmpty() && !uiState.cargando) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Text(
                text = "No hay nuevos conductores pendientes de aprobación.",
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
            items(uiState.nuevosConductores, key = { it.id }) { candidato ->
                TarjetaCandidatoConductor(
                    candidato = candidato,
                    opcionesVehiculos = opcionesVehiculos,
                    habilitado = !uiState.cargando,
                    onAceptar = { licencia, vehiculoId ->
                        adminViewModel.aceptarConductor(candidato.id, licencia, vehiculoId)
                    },
                    onRechazar = {
                        adminViewModel.rechazarConductor(candidato.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun TarjetaCandidatoConductor(
    candidato: Usuario,
    opcionesVehiculos: List<Pair<Long, String>>,
    habilitado: Boolean,
    onAceptar: (String, Long) -> Unit,
    onRechazar: () -> Unit
) {
    var numeroLicencia by remember { mutableStateOf("") }
    var vehiculoId by remember(opcionesVehiculos) {
        mutableLongStateOf(opcionesVehiculos.firstOrNull()?.first ?: 0L)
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = candidato.nombre,
                    style = MaterialTheme.typography.titleSmall
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "Pendiente #${candidato.id}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Text(
                text = "Correo: ${candidato.correo}",
                style = MaterialTheme.typography.bodySmall
            )

            if (!candidato.telefono.isNullOrBlank()) {
                Text(
                    text = "Teléfono: ${candidato.telefono}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = numeroLicencia,
                onValueChange = { numeroLicencia = it },
                label = { Text("N° de licencia para habilitar") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            SelectorOpcion(
                titulo = "Vehículo activo",
                opciones = opcionesVehiculos,
                seleccionadaId = vehiculoId,
                onSeleccionar = { vehiculoId = it }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRechazar,
                    enabled = habilitado,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Rechazar")
                }

                Button(
                    onClick = { onAceptar(numeroLicencia, vehiculoId) },
                    enabled = habilitado && opcionesVehiculos.isNotEmpty(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Aceptar")
                }
            }
        }
    }
}

@Composable
private fun SeccionVehiculos(
    uiState: AdminUiState,
    adminViewModel: AdminViewModel
) {
    var mostrarCatalogoBase by remember { mutableStateOf(false) }
    var nombreMarca by remember { mutableStateOf("") }
    var nombreModelo by remember { mutableStateOf("") }
    var marcaSeleccionadaId by remember(uiState.marcas) {
        mutableLongStateOf(uiState.marcas.firstOrNull()?.id ?: 0L)
    }

    var patenteVehiculo by remember { mutableStateOf("") }
    var anioVehiculo by remember { mutableStateOf("") }
    var modeloSeleccionadoId by remember(uiState.modelos) {
        mutableLongStateOf(uiState.modelos.firstOrNull()?.id ?: 0L)
    }

    val opcionesMarcas = uiState.marcas.map { it.id to it.nombre }
    val opcionesModelos = uiState.modelos.map {
        val prefijo = if (it.marcaNombre.isNullOrBlank()) "" else "${it.marcaNombre} - "
        it.id to "$prefijo${it.nombre}"
    }

    val formaCampo = RoundedCornerShape(12.dp)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Registrar nuevo vehículo",
                            style = MaterialTheme.typography.titleSmall
                        )

                        OutlinedButton(
                            onClick = { mostrarCatalogoBase = !mostrarCatalogoBase },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (mostrarCatalogoBase) "Ocultar marcas" else "Nueva marca/modelo",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    if (mostrarCatalogoBase) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = nombreMarca,
                                    onValueChange = { nombreMarca = it },
                                    label = { Text("Nueva marca") },
                                    singleLine = true,
                                    shape = formaCampo,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedButton(
                                    onClick = {
                                        adminViewModel.crearMarca(nombreMarca)
                                        nombreMarca = ""
                                    },
                                    enabled = !uiState.cargando,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Guardar Marca")
                                }

                                SelectorOpcion(
                                    titulo = "Marca",
                                    opciones = opcionesMarcas,
                                    seleccionadaId = marcaSeleccionadaId,
                                    onSeleccionar = { marcaSeleccionadaId = it }
                                )

                                OutlinedTextField(
                                    value = nombreModelo,
                                    onValueChange = { nombreModelo = it },
                                    label = { Text("Nuevo modelo") },
                                    singleLine = true,
                                    shape = formaCampo,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedButton(
                                    onClick = {
                                        adminViewModel.crearModelo(nombreModelo, marcaSeleccionadaId)
                                        nombreModelo = ""
                                    },
                                    enabled = !uiState.cargando && opcionesMarcas.isNotEmpty(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Guardar Modelo")
                                }
                            }
                        }
                    }

                    SelectorOpcion(
                        titulo = "Modelo",
                        opciones = opcionesModelos,
                        seleccionadaId = modeloSeleccionadoId,
                        onSeleccionar = { modeloSeleccionadoId = it }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = patenteVehiculo,
                            onValueChange = { patenteVehiculo = it },
                            label = { Text("Patente") },
                            singleLine = true,
                            shape = formaCampo,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = anioVehiculo,
                            onValueChange = { anioVehiculo = it },
                            label = { Text("Año (opc.)") },
                            singleLine = true,
                            shape = formaCampo,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = {
                            adminViewModel.crearVehiculo(
                                patenteVehiculo,
                                anioVehiculo,
                                modeloSeleccionadoId
                            )
                            patenteVehiculo = ""
                            anioVehiculo = ""
                        },
                        enabled = !uiState.cargando && opcionesModelos.isNotEmpty(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Registrar Vehículo")
                    }
                }
            }
        }

        item {
            Text(
                text = "Flota registrada (${uiState.vehiculos.size})",
                style = MaterialTheme.typography.titleSmall
            )
        }

        if (uiState.vehiculos.isEmpty() && !uiState.cargando) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = "No hay vehículos registrados.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(uiState.vehiculos, key = { it.id }) { vehiculo ->
                TarjetaVehiculoAdmin(
                    vehiculo = vehiculo,
                    habilitado = !uiState.cargando,
                    onCambiarBaja = { darDeBaja ->
                        adminViewModel.cambiarEstadoBajaVehiculo(vehiculo, darDeBaja)
                    }
                )
            }
        }
    }
}

@Composable
private fun TarjetaVehiculoAdmin(
    vehiculo: VehiculoResponse,
    habilitado: Boolean,
    onCambiarBaja: (Boolean) -> Unit
) {
    val estaDeBaja = vehiculo.patente.endsWith(AdminViewModel.SUFIJO_BAJA)
    val patenteVisible = vehiculo.patente.removeSuffix(AdminViewModel.SUFIJO_BAJA).trim()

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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = patenteVisible,
                        style = MaterialTheme.typography.titleSmall
                    )
                    val detalleModelo = "${vehiculo.marcaNombre ?: ""} ${vehiculo.modeloNombre ?: ""}".trim()
                    val textoAnio = if (vehiculo.anio != null) " | Año ${vehiculo.anio}" else ""
                    Text(
                        text = "$detalleModelo$textoAnio",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (estaDeBaja) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = if (estaDeBaja) "De baja" else "Activo",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (estaDeBaja) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }
            }

            OutlinedButton(
                onClick = { onCambiarBaja(!estaDeBaja) },
                enabled = habilitado,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (estaDeBaja) "Reactivar vehículo" else "Dar de baja")
            }
        }
    }
}

@Composable
private fun SelectorOpcion(
    titulo: String,
    opciones: List<Pair<Long, String>>,
    seleccionadaId: Long,
    onSeleccionar: (Long) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    val etiquetaActual = opciones.firstOrNull { it.first == seleccionadaId }?.second
        ?: if (opciones.isEmpty()) "Sin opciones disponibles" else "Seleccionar"

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { if (opciones.isNotEmpty()) expandido = true },
            enabled = opciones.isNotEmpty(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("$titulo: $etiquetaActual")
        }

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            opciones.forEach { (id, nombre) ->
                DropdownMenuItem(
                    text = { Text(nombre) },
                    onClick = {
                        onSeleccionar(id)
                        expandido = false
                    }
                )
            }
        }
    }
}
