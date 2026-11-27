package com.example.movilbelmonte.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.example.movilbelmonte.model.ConductorResponse
import com.example.movilbelmonte.model.SolicitudResponse
import com.example.movilbelmonte.model.ViajeResponse
import com.example.movilbelmonte.viewmodel.AdminUiState
import com.example.movilbelmonte.viewmodel.AdminViewModel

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

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { adminViewModel.cargarDatos() },
                            enabled = !uiState.cargando,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Actualizar")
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
                if (uiState.pestanaSeleccionada == 0) {
                    Button(
                        onClick = { adminViewModel.cambiarPestana(0) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Despacho")
                    }
                } else {
                    OutlinedButton(
                        onClick = { adminViewModel.cambiarPestana(0) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Despacho")
                    }
                }

                if (uiState.pestanaSeleccionada == 1) {
                    Button(
                        onClick = { adminViewModel.cambiarPestana(1) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Flota y Choferes")
                    }
                } else {
                    OutlinedButton(
                        onClick = { adminViewModel.cambiarPestana(1) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Flota y Choferes")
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

            if (uiState.pestanaSeleccionada == 0) {
                VistaDespacho(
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
private fun VistaDespacho(
    adminId: Long,
    uiState: AdminUiState,
    adminViewModel: AdminViewModel
) {
    val opcionesConductores = uiState.conductoresDisponibles.map { conductor ->
        val patente = conductor.vehiculoPatente ?: "Sin patente"
        conductor.id to "Conductor #${conductor.id} - $patente"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
            Text(
                text = "Solicitudes Pendientes (${uiState.solicitudesPendientes.size})",
                style = MaterialTheme.typography.titleSmall
            )
        }

        if (uiState.solicitudesPendientes.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = "No hay solicitudes pendientes por asignar.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(uiState.solicitudesPendientes, key = { "sol_${it.id}" }) { solicitud ->
                TarjetaSolicitudPendiente(
                    solicitud = solicitud,
                    opcionesConductores = opcionesConductores,
                    habilitado = !uiState.cargando,
                    onAsignar = { conductorId ->
                        adminViewModel.asignarConductor(solicitud.id, conductorId, adminId)
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Viajes Registrados (${uiState.viajes.size})",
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
                        text = "No hay viajes registrados.",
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
private fun TarjetaSolicitudPendiente(
    solicitud: SolicitudResponse,
    opcionesConductores: List<Pair<Long, String>>,
    habilitado: Boolean,
    onAsignar: (Long) -> Unit
) {
    var conductorElegidoId by remember(opcionesConductores) {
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
            Text(
                text = "Solicitud #${solicitud.id}  |  ${solicitud.fecha} ${solicitud.hora}",
                style = MaterialTheme.typography.titleSmall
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
                titulo = "Conductor",
                opciones = opcionesConductores,
                seleccionadaId = conductorElegidoId,
                onSeleccionar = { conductorElegidoId = it }
            )

            Button(
                onClick = { onAsignar(conductorElegidoId) },
                enabled = habilitado && opcionesConductores.isNotEmpty(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Asignar Conductor")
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

    var usuarioConductorId by remember { mutableStateOf("") }
    var numeroLicencia by remember { mutableStateOf("") }
    var vehiculoSeleccionadoId by remember(uiState.vehiculos) {
        mutableLongStateOf(uiState.vehiculos.firstOrNull()?.id ?: 0L)
    }

    val opcionesMarcas = uiState.marcas.map { it.id to it.nombre }
    val opcionesModelos = uiState.modelos.map {
        val prefijo = if (it.marcaNombre.isNullOrBlank()) "" else "${it.marcaNombre} - "
        it.id to "$prefijo${it.nombre}"
    }
    val opcionesVehiculos = uiState.vehiculos.map {
        it.id to "${it.patente} (${it.marcaNombre ?: ""} ${it.modeloNombre ?: ""})".trim()
    }

    val formaCampo = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Registrar Marca", style = MaterialTheme.typography.titleSmall)

                OutlinedTextField(
                    value = nombreMarca,
                    onValueChange = { nombreMarca = it },
                    label = { Text("Nombre de la marca") },
                    singleLine = true,
                    shape = formaCampo,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        adminViewModel.crearMarca(nombreMarca)
                        nombreMarca = ""
                    },
                    enabled = !uiState.cargando,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Crear Marca")
                }
            }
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
                Text("Registrar Modelo", style = MaterialTheme.typography.titleSmall)

                SelectorOpcion(
                    titulo = "Marca",
                    opciones = opcionesMarcas,
                    seleccionadaId = marcaSeleccionadaId,
                    onSeleccionar = { marcaSeleccionadaId = it }
                )

                OutlinedTextField(
                    value = nombreModelo,
                    onValueChange = { nombreModelo = it },
                    label = { Text("Nombre del modelo") },
                    singleLine = true,
                    shape = formaCampo,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        adminViewModel.crearModelo(nombreModelo, marcaSeleccionadaId)
                        nombreModelo = ""
                    },
                    enabled = !uiState.cargando && opcionesMarcas.isNotEmpty(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Crear Modelo")
                }
            }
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
                Text("Registrar Vehículo", style = MaterialTheme.typography.titleSmall)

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
                    Text("Crear Vehículo")
                }
            }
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
                Text("Habilitar Conductor", style = MaterialTheme.typography.titleSmall)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = usuarioConductorId,
                        onValueChange = { usuarioConductorId = it },
                        label = { Text("ID Usuario") },
                        singleLine = true,
                        shape = formaCampo,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = numeroLicencia,
                        onValueChange = { numeroLicencia = it },
                        label = { Text("N° Licencia") },
                        singleLine = true,
                        shape = formaCampo,
                        modifier = Modifier.weight(1f)
                    )
                }

                SelectorOpcion(
                    titulo = "Vehículo",
                    opciones = opcionesVehiculos,
                    seleccionadaId = vehiculoSeleccionadoId,
                    onSeleccionar = { vehiculoSeleccionadoId = it }
                )

                Button(
                    onClick = {
                        adminViewModel.habilitarConductor(
                            usuarioConductorId,
                            numeroLicencia,
                            vehiculoSeleccionadoId
                        )
                        usuarioConductorId = ""
                        numeroLicencia = ""
                    },
                    enabled = !uiState.cargando && opcionesVehiculos.isNotEmpty(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Habilitar Conductor")
                }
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