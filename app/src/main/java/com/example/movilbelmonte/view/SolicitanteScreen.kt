package com.example.movilbelmonte.view

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.window.Dialog
import com.example.movilbelmonte.R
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
    var mostrarDialogoFiltros by remember { mutableStateOf(false) }

    LaunchedEffect(solicitanteId) {
        solicitanteViewModel.cargarDatos(solicitanteId)
    }

    val hoy = LocalDate.now()
    val hayFiltroActivo = uiState.filtroEstadoId != null ||
        uiState.filtroSoloHoy ||
        uiState.filtroComunaId > 0L ||
        uiState.filtroTexto.isNotBlank()

    val solicitudesFiltradas = remember(
        uiState.solicitudes,
        uiState.filtroEstadoId,
        uiState.filtroSoloHoy,
        uiState.filtroComunaId,
        uiState.filtroTexto
    ) {
        uiState.solicitudes.filter { solicitud ->
            val cumpleEstado = uiState.filtroEstadoId == null ||
                solicitud.estadoId == uiState.filtroEstadoId

            val cumpleFecha = !uiState.filtroSoloHoy || solicitud.fecha == hoy

            val cumpleComuna = uiState.filtroComunaId <= 0L ||
                solicitud.origen?.comunaId == uiState.filtroComunaId ||
                solicitud.destino?.comunaId == uiState.filtroComunaId

            val texto = uiState.filtroTexto
            val cumpleTexto = texto.isBlank() ||
                (solicitud.pasajero?.nombre?.contains(texto, ignoreCase = true) == true) ||
                (solicitud.origen?.calle?.contains(texto, ignoreCase = true) == true) ||
                (solicitud.destino?.calle?.contains(texto, ignoreCase = true) == true) ||
                (solicitud.numeroVuelo?.contains(texto, ignoreCase = true) == true)

            cumpleEstado && cumpleFecha && cumpleComuna && cumpleTexto
        }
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
            if (!uiState.mostrandoMapaCompleto) {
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
                                text = "Usuario",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = nombreUsuario,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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

            when {
                uiState.mostrandoMapaCompleto -> {
                    MapaCompletoUsuario(
                        onCerrarMapa = { solicitanteViewModel.cerrarMapaCompleto() },
                        onQuieroIrAlla = { lat, lon ->
                            solicitanteViewModel.seleccionarPuntoMapa(
                                latitud = lat,
                                longitud = lon,
                                esDestino = true
                            )
                        },
                        onPuntoDePartida = { lat, lon ->
                            solicitanteViewModel.seleccionarPuntoMapa(
                                latitud = lat,
                                longitud = lon,
                                esDestino = false
                            )
                        }
                    )
                }

                uiState.mostrandoFormulario -> {
                    FormularioNuevaSolicitud(
                        comunas = uiState.comunas,
                        cargando = uiState.cargando,
                        nombreUsuarioActual = uiState.miNombre.ifBlank { nombreUsuario },
                        telefonoUsuarioActual = uiState.miTelefono,
                        origenCalleInicial = uiState.origenCalleInicial,
                        origenComunaInicialId = uiState.origenComunaInicialId,
                        destinoCalleInicial = uiState.destinoCalleInicial,
                        destinoComunaInicialId = uiState.destinoComunaInicialId,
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
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            MiniMapaUsuario(
                                onAbrirMapaCompleto = { solicitanteViewModel.abrirMapaCompleto() },
                                onQuieroIrAlla = { lat, lon ->
                                    solicitanteViewModel.seleccionarPuntoMapa(
                                        latitud = lat,
                                        longitud = lon,
                                        esDestino = true
                                    )
                                },
                                onPuntoDePartida = { lat, lon ->
                                    solicitanteViewModel.seleccionarPuntoMapa(
                                        latitud = lat,
                                        longitud = lon,
                                        esDestino = false
                                    )
                                }
                            )
                        }

                        item {
                            Button(
                                onClick = { solicitanteViewModel.abrirFormulario() },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Solicitar viaje")
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Lista de viajes",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    if (hayFiltroActivo) {
                                        Text(
                                            text = "Mostrando ${solicitudesFiltradas.size} de ${uiState.solicitudes.size}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (hayFiltroActivo) {
                                        FilledTonalIconButton(
                                            onClick = { mostrarDialogoFiltros = true },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_filter_list),
                                                contentDescription = "Filtrar viajes",
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    } else {
                                        OutlinedIconButton(
                                            onClick = { mostrarDialogoFiltros = true },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_filter_list),
                                                contentDescription = "Filtrar viajes",
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    OutlinedIconButton(
                                        onClick = { solicitanteViewModel.cargarDatos(solicitanteId) },
                                        enabled = !uiState.cargando,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_refresh),
                                            contentDescription = "Actualizar viajes",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (solicitudesFiltradas.isEmpty() && !uiState.cargando) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    val mensajeVacio = if (uiState.solicitudes.isEmpty()) {
                                        "Aún no tienes viajes solicitados."
                                    } else {
                                        "Ningún viaje coincide con los filtros aplicados."
                                    }
                                    Text(
                                        text = mensajeVacio,
                                        modifier = Modifier.padding(20.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(solicitudesFiltradas, key = { it.id }) { solicitud ->
                                SolicitudItemCard(
                                    solicitud = solicitud,
                                    habilitado = !uiState.cargando,
                                    onVerQr = { solicitanteViewModel.mostrarQrViaje(solicitud.id) },
                                    onCancelar = { solicitanteViewModel.cancelarSolicitud(solicitud.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val qrViajeId = uiState.idViajeQrVisible
    if (qrViajeId != null) {
        DialogoQrViaje(
            viajeId = qrViajeId,
            onCerrar = { solicitanteViewModel.cerrarQrViaje() }
        )
    }

    if (mostrarDialogoFiltros) {
        DialogoFiltrosViajes(
            comunas = uiState.comunas,
            estadoInicialId = uiState.filtroEstadoId,
            soloHoyInicial = uiState.filtroSoloHoy,
            comunaInicialId = uiState.filtroComunaId,
            textoInicial = uiState.filtroTexto,
            onAplicar = { estadoId, soloHoy, comunaId, texto ->
                solicitanteViewModel.actualizarFiltros(estadoId, soloHoy, comunaId, texto)
                mostrarDialogoFiltros = false
            },
            onLimpiar = {
                solicitanteViewModel.limpiarFiltros()
                mostrarDialogoFiltros = false
            },
            onCerrar = { mostrarDialogoFiltros = false }
        )
    }
}

@Composable
private fun DialogoFiltrosViajes(
    comunas: List<ComunaResponse>,
    estadoInicialId: Long?,
    soloHoyInicial: Boolean,
    comunaInicialId: Long,
    textoInicial: String,
    onAplicar: (Long?, Boolean, Long, String) -> Unit,
    onLimpiar: () -> Unit,
    onCerrar: () -> Unit
) {
    var estadoSeleccionado by remember { mutableStateOf(estadoInicialId) }
    var soloHoy by remember { mutableStateOf(soloHoyInicial) }
    var comunaId by remember { mutableLongStateOf(comunaInicialId) }
    var textoBusqueda by remember { mutableStateOf(textoInicial) }
    var menuComunaAbierto by remember { mutableStateOf(false) }

    val nombreComunaActual = if (comunaId == 0L) {
        "Todas las comunas"
    } else {
        comunas.firstOrNull { it.id == comunaId }?.nombre ?: "Todas las comunas"
    }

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
                    text = "Filtrar viajes",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Estado",
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BotonChipFiltro(
                        texto = "Todos",
                        activo = estadoSeleccionado == null,
                        onClick = { estadoSeleccionado = null },
                        modifier = Modifier.weight(1f)
                    )
                    BotonChipFiltro(
                        texto = "Pendiente",
                        activo = estadoSeleccionado == 1L,
                        onClick = { estadoSeleccionado = 1L },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BotonChipFiltro(
                        texto = "Asignada",
                        activo = estadoSeleccionado == 2L,
                        onClick = { estadoSeleccionado = 2L },
                        modifier = Modifier.weight(1f)
                    )
                    BotonChipFiltro(
                        texto = "Cancelada",
                        activo = estadoSeleccionado == 3L,
                        onClick = { estadoSeleccionado = 3L },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "Fecha",
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BotonChipFiltro(
                        texto = "Todas",
                        activo = !soloHoy,
                        onClick = { soloHoy = false },
                        modifier = Modifier.weight(1f)
                    )
                    BotonChipFiltro(
                        texto = "Solo hoy",
                        activo = soloHoy,
                        onClick = { soloHoy = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "Comuna (origen o destino)",
                    style = MaterialTheme.typography.labelLarge
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { menuComunaAbierto = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(nombreComunaActual)
                    }

                    DropdownMenu(
                        expanded = menuComunaAbierto,
                        onDismissRequest = { menuComunaAbierto = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Todas las comunas") },
                            onClick = {
                                comunaId = 0L
                                menuComunaAbierto = false
                            }
                        )
                        comunas.forEach { comuna ->
                            DropdownMenuItem(
                                text = { Text(comuna.nombre) },
                                onClick = {
                                    comunaId = comuna.id
                                    menuComunaAbierto = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = textoBusqueda,
                    onValueChange = { textoBusqueda = it },
                    label = { Text("Pasajero, calle o vuelo") },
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
                        onClick = {
                            onAplicar(estadoSeleccionado, soloHoy, comunaId, textoBusqueda)
                        },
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

@Composable
private fun BotonChipFiltro(
    texto: String,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activo) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            modifier = modifier
        ) {
            Text(texto, style = MaterialTheme.typography.labelMedium)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            modifier = modifier
        ) {
            Text(texto, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun SolicitudItemCard(
    solicitud: SolicitudResponse,
    habilitado: Boolean,
    onVerQr: () -> Unit,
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
                    text = "Viaje #${solicitud.id}",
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

            if (solicitud.estadoId != 3L) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onVerQr,
                        enabled = habilitado,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_qr_code),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Ver QR")
                    }

                    if (solicitud.estadoId == 1L) {
                        OutlinedButton(
                            onClick = onCancelar,
                            enabled = habilitado,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancelar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormularioNuevaSolicitud(
    comunas: List<ComunaResponse>,
    cargando: Boolean,
    nombreUsuarioActual: String,
    telefonoUsuarioActual: String,
    origenCalleInicial: String,
    origenComunaInicialId: Long,
    destinoCalleInicial: String,
    destinoComunaInicialId: Long,
    onConfirmar: (
        String, String, String, String,
        String, Long, String, Long,
        String, String
    ) -> Unit,
    onVolver: () -> Unit
) {
    BackHandler {
        onVolver()
    }

    var viajeParaMi by remember { mutableStateOf(false) }
    var fecha by remember { mutableStateOf(LocalDate.now().toString()) }
    var hora by remember { mutableStateOf("") }
    var pasajeroNombre by remember { mutableStateOf("") }
    var pasajeroTelefono by remember { mutableStateOf("") }
    var origenCalle by remember(origenCalleInicial) { mutableStateOf(origenCalleInicial) }
    var origenComunaId by remember(origenComunaInicialId, comunas) {
        mutableLongStateOf(
            if (origenComunaInicialId > 0L) origenComunaInicialId
            else comunas.firstOrNull()?.id ?: 0L
        )
    }
    var destinoCalle by remember(destinoCalleInicial) { mutableStateOf(destinoCalleInicial) }
    var destinoComunaId by remember(destinoComunaInicialId, comunas) {
        mutableLongStateOf(
            if (destinoComunaInicialId > 0L) destinoComunaInicialId
            else comunas.firstOrNull()?.id ?: 0L
        )
    }
    var numeroVuelo by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }

    LaunchedEffect(viajeParaMi, nombreUsuarioActual, telefonoUsuarioActual) {
        if (viajeParaMi) {
            pasajeroNombre = nombreUsuarioActual
            pasajeroTelefono = telefonoUsuarioActual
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Solicitar viaje",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Viaje para mi",
                        style = MaterialTheme.typography.labelLarge
                    )

                    Switch(
                        checked = viajeParaMi,
                        onCheckedChange = { seleccionado ->
                            viajeParaMi = seleccionado
                            if (seleccionado) {
                                pasajeroNombre = nombreUsuarioActual
                                pasajeroTelefono = telefonoUsuarioActual
                            } else {
                                pasajeroNombre = ""
                                pasajeroTelefono = ""
                            }
                        }
                    )
                }
            }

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
                enabled = !viajeParaMi,
                singleLine = true,
                shape = formaCampo,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = pasajeroTelefono,
                onValueChange = { pasajeroTelefono = it },
                label = { Text("Teléfono del pasajero (opcional)") },
                enabled = !viajeParaMi,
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
