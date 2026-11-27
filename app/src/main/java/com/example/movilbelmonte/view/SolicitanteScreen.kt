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
import com.example.movilbelmonte.model.ComunaResponse
import com.example.movilbelmonte.model.SolicitudResponse
import com.example.movilbelmonte.viewmodel.SolicitanteViewModel
import java.time.LocalDate

@Composable
fun SolicitanteScreen(
    solicitanteId: Long,
    nombreUsuario: String,
    solicitanteViewModel: SolicitanteViewModel,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by solicitanteViewModel.uiState.collectAsState()

    LaunchedEffect(solicitanteId) {
        solicitanteViewModel.cargarDatos(solicitanteId)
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
                            text = "Mis Solicitudes",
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
                            onClick = { solicitanteViewModel.cargarDatos(solicitanteId) },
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

            if (uiState.mostrandoFormulario) {
                FormularioNuevaSolicitud(
                    comunas = uiState.comunas,
                    cargando = uiState.cargando,
                    onConfirmar = { fecha, hora, pasajero, telefono, origCalle, origComuna, destCalle, destComuna, vuelo, obs ->
                        solicitanteViewModel.crearSolicitud(
                            solicitanteId = solicitanteId,
                            fechaTexto = fecha,
                            horaTexto = hora,
                            pasajeroNombre = pasajero,
                            pasajeroTelefono = telefono,
                            origenCalle = origCalle,
                            origenComunaId = origComuna,
                            destinoCalle = destCalle,
                            destinoComunaId = destComuna,
                            numeroVuelo = vuelo,
                            observaciones = obs
                        )
                    },
                    onVolver = { solicitanteViewModel.cerrarFormulario() }
                )
            } else {
                Button(
                    onClick = { solicitanteViewModel.abrirFormulario() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Nueva Solicitud")
                }

                if (uiState.solicitudes.isEmpty() && !uiState.cargando) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Text(
                            text = "Aún no tienes solicitudes registradas.",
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
                        items(uiState.solicitudes, key = { it.id }) { solicitud ->
                            SolicitudItemCard(
                                solicitud = solicitud,
                                habilitado = !uiState.cargando,
                                onCancelar = { solicitanteViewModel.cancelarSolicitud(solicitud.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SolicitudItemCard(
    solicitud: SolicitudResponse,
    habilitado: Boolean,
    onCancelar: () -> Unit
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
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = solicitud.estadoNombre ?: "Estado ${solicitud.estadoId}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Text(
                text = "Fecha: ${solicitud.fecha}  |  Hora: ${solicitud.hora}",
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

            if (!solicitud.numeroVuelo.isNullOrBlank()) {
                Text(
                    text = "Vuelo: ${solicitud.numeroVuelo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!solicitud.observaciones.isNullOrBlank()) {
                Text(
                    text = "Nota: ${solicitud.observaciones}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (solicitud.estadoId == 1L) {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onCancelar,
                    enabled = habilitado,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar Solicitud")
                }
            }
        }
    }
}

@Composable
private fun FormularioNuevaSolicitud(
    comunas: List<ComunaResponse>,
    cargando: Boolean,
    onConfirmar: (
        String, String, String, String,
        String, Long, String, Long,
        String, String
    ) -> Unit,
    onVolver: () -> Unit
) {
    var fecha by remember { mutableStateOf(LocalDate.now().toString()) }
    var hora by remember { mutableStateOf("") }
    var pasajeroNombre by remember { mutableStateOf("") }
    var pasajeroTelefono by remember { mutableStateOf("") }
    var origenCalle by remember { mutableStateOf("") }
    var origenComunaId by remember { mutableLongStateOf(comunas.firstOrNull()?.id ?: 0L) }
    var destinoCalle by remember { mutableStateOf("") }
    var destinoComunaId by remember { mutableLongStateOf(comunas.firstOrNull()?.id ?: 0L) }
    var numeroVuelo by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }

    LaunchedEffect(comunas) {
        if (origenComunaId == 0L && comunas.isNotEmpty()) {
            origenComunaId = comunas.first().id
        }
        if (destinoComunaId == 0L && comunas.isNotEmpty()) {
            destinoComunaId = comunas.first().id
        }
    }

    val formaCampo = RoundedCornerShape(12.dp)

    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Nueva Solicitud de Traslado",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = fecha,
                    onValueChange = { fecha = it },
                    label = { Text("Fecha (AAAA-MM-DD)") },
                    singleLine = true,
                    shape = formaCampo,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = hora,
                    onValueChange = { hora = it },
                    label = { Text("Hora (HH:MM)") },
                    singleLine = true,
                    shape = formaCampo,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = pasajeroNombre,
                onValueChange = { pasajeroNombre = it },
                label = { Text("Nombre del pasajero") },
                singleLine = true,
                shape = formaCampo,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = pasajeroTelefono,
                onValueChange = { pasajeroTelefono = it },
                label = { Text("Teléfono del pasajero (opcional)") },
                singleLine = true,
                shape = formaCampo,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = origenCalle,
                onValueChange = { origenCalle = it },
                label = { Text("Dirección de origen") },
                singleLine = true,
                shape = formaCampo,
                modifier = Modifier.fillMaxWidth()
            )

            SelectorComuna(
                titulo = "Comuna de origen",
                comunas = comunas,
                seleccionadaId = origenComunaId,
                onSeleccionar = { origenComunaId = it }
            )

            OutlinedTextField(
                value = destinoCalle,
                onValueChange = { destinoCalle = it },
                label = { Text("Dirección de destino") },
                singleLine = true,
                shape = formaCampo,
                modifier = Modifier.fillMaxWidth()
            )

            SelectorComuna(
                titulo = "Comuna de destino",
                comunas = comunas,
                seleccionadaId = destinoComunaId,
                onSeleccionar = { destinoComunaId = it }
            )

            OutlinedTextField(
                value = numeroVuelo,
                onValueChange = { numeroVuelo = it },
                label = { Text("Número de vuelo (opcional)") },
                singleLine = true,
                shape = formaCampo,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = observaciones,
                onValueChange = { observaciones = it },
                label = { Text("Observaciones (opcional)") },
                singleLine = true,
                shape = formaCampo,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onConfirmar(
                        fecha, hora, pasajeroNombre, pasajeroTelefono,
                        origenCalle, origenComunaId, destinoCalle, destinoComunaId,
                        numeroVuelo, observaciones
                    )
                },
                enabled = !cargando,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Confirmar Solicitud")
            }

            OutlinedButton(
                onClick = onVolver,
                enabled = !cargando,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver")
            }
        }
    }
}

@Composable
private fun SelectorComuna(
    titulo: String,
    comunas: List<ComunaResponse>,
    seleccionadaId: Long,
    onSeleccionar: (Long) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    val nombreActual = comunas.firstOrNull { it.id == seleccionadaId }?.nombre ?: "Seleccionar"

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expandido = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("$titulo: $nombreActual")
        }

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            comunas.forEach { comuna ->
                DropdownMenuItem(
                    text = { Text(comuna.nombre) },
                    onClick = {
                        onSeleccionar(comuna.id)
                        expandido = false
                    }
                )
            }
        }
    }
}