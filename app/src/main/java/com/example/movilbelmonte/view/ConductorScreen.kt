package com.example.movilbelmonte.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.movilbelmonte.model.ViajeResponse
import com.example.movilbelmonte.viewmodel.ConductorViewModel

@Composable
fun ConductorScreen(
    conductorId: Long,
    nombreUsuario: String,
    conductorViewModel: ConductorViewModel,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by conductorViewModel.uiState.collectAsState()

    LaunchedEffect(conductorId) {
        conductorViewModel.cargarDatos(conductorId)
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
                            text = "Panel del Conductor",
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
                            onClick = { conductorViewModel.cargarDatos(conductorId) },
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

            if (uiState.perfilHabilitado) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Estado operativo",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = if (uiState.disponible) "Disponible" else "Ocupado",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = uiState.disponible,
                            onCheckedChange = { nuevo ->
                                conductorViewModel.cambiarDisponibilidad(conductorId, nuevo)
                            },
                            enabled = !uiState.cargando
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.soloViajesDeHoy) {
                        Button(
                            onClick = { conductorViewModel.cambiarFiltroViajes(conductorId, true) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Viajes de Hoy")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { conductorViewModel.cambiarFiltroViajes(conductorId, true) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Viajes de Hoy")
                        }
                    }

                    if (!uiState.soloViajesDeHoy) {
                        Button(
                            onClick = { conductorViewModel.cambiarFiltroViajes(conductorId, false) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Todos Mis Viajes")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { conductorViewModel.cambiarFiltroViajes(conductorId, false) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Todos Mis Viajes")
                        }
                    }
                }

                if (uiState.viajes.isEmpty() && !uiState.cargando) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Text(
                            text = "No hay viajes asignados para este filtro.",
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
                        items(uiState.viajes, key = { it.id }) { viaje ->
                            ViajeConductorCard(
                                viaje = viaje,
                                habilitado = !uiState.cargando,
                                onIniciar = { conductorViewModel.iniciarViaje(viaje.id) },
                                onFinalizar = { conductorViewModel.finalizarViaje(viaje.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ViajeConductorCard(
    viaje: ViajeResponse,
    habilitado: Boolean,
    onIniciar: () -> Unit,
    onFinalizar: () -> Unit
) {
    val solicitud = viaje.solicitud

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
                    text = "Viaje #${viaje.id}",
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

            if (viaje.estadoId == 1L) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onIniciar,
                    enabled = habilitado,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Iniciar Viaje")
                }
            }

            if (viaje.estadoId == 2L) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onFinalizar,
                    enabled = habilitado,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Finalizar Viaje")
                }
            }
        }
    }
}