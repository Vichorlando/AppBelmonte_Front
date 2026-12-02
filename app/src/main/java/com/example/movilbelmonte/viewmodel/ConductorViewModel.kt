package com.example.movilbelmonte.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movilbelmonte.model.SolicitudResponse
import com.example.movilbelmonte.model.ViajeResponse
import com.example.movilbelmonte.repository.ConductorRepository
import com.example.movilbelmonte.repository.SolicitudTrasladoRepository
import com.example.movilbelmonte.repository.ViajeRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ConductorUiState(
    val cargando: Boolean = false,
    val perfilHabilitado: Boolean = false,
    val revisionPendiente: Boolean = false,
    val disponible: Boolean = false,
    val numeroLicencia: String = "",
    val vehiculoPatente: String = "",
    val vehiculoModelo: String = "",
    val vehiculoDeBaja: Boolean = false,
    val pestanaSeleccionada: Int = 0,
    val mostrandoBusquedaViajes: Boolean = false,
    val mostrandoEscanerQr: Boolean = false,
    val solicitudesSinConductor: List<SolicitudResponse> = emptyList(),
    val viajes: List<ViajeResponse> = emptyList(),
    val solicitudEnMapa: SolicitudResponse? = null,
    val filtroHistorialSoloHoy: Boolean = false,
    val filtroHistorialTexto: String = "",
    val mensajeExito: String? = null,
    val mensajeError: String? = null
)

class ConductorViewModel(
    private val conductorRepository: ConductorRepository,
    private val viajeRepository: ViajeRepository,
    private val solicitudRepository: SolicitudTrasladoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConductorUiState())
    val uiState: StateFlow<ConductorUiState> = _uiState.asStateFlow()

    fun cambiarPestana(indice: Int) {
        _uiState.value = _uiState.value.copy(
            pestanaSeleccionada = indice,
            mensajeError = null,
            mensajeExito = null
        )
    }

    fun abrirBusquedaViajes() {
        _uiState.value = _uiState.value.copy(
            mostrandoBusquedaViajes = true,
            mostrandoEscanerQr = false,
            solicitudEnMapa = null,
            mensajeError = null,
            mensajeExito = null
        )
        cargarViajesSinConductor()
    }

    fun cerrarBusquedaViajes() {
        _uiState.value = _uiState.value.copy(
            mostrandoBusquedaViajes = false
        )
    }

    fun cargarViajesSinConductor() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null
            )

            val resultado = solicitudRepository.sincronizarTodas(estadoId = 1L)
            val pendientes = resultado.getOrNull()

            if (pendientes != null) {
                val ordenadas = pendientes.sortedWith(
                    compareBy<SolicitudResponse> { it.fecha }.thenBy { it.hora }
                )
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    solicitudesSinConductor = ordenadas
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudieron cargar los viajes disponibles."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun tomarViaje(conductorId: Long, solicitudId: Long) {
        if (_uiState.value.vehiculoDeBaja) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "No puedes tomar viajes mientras tu vehículo esté dado de baja."
            )
            return
        }

        if (_uiState.value.viajes.any { it.estadoId == 2L }) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Debes finalizar tu viaje en curso antes de tomar otro."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            var estadoDisponible = _uiState.value.disponible
            if (!estadoDisponible) {
                val habilitado = conductorRepository
                    .cambiarDisponibilidad(conductorId, true)
                    .getOrNull()
                if (habilitado == null) {
                    _uiState.value = _uiState.value.copy(
                        cargando = false,
                        mensajeError = "No se pudo habilitar tu disponibilidad para tomar el viaje."
                    )
                    return@launch
                }
                estadoDisponible = habilitado.disponible
            }

            val resultado = viajeRepository.asignar(
                solicitudId = solicitudId,
                conductorId = conductorId,
                asignadoPorId = conductorId
            )
            val viajeTomado = resultado.getOrNull()

            if (viajeTomado != null) {
                val pendientesRestantes = _uiState.value.solicitudesSinConductor.filter {
                    it.id != solicitudId
                }
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    disponible = estadoDisponible,
                    mostrandoBusquedaViajes = false,
                    pestanaSeleccionada = 0,
                    solicitudesSinConductor = pendientesRestantes,
                    viajes = listOf(viajeTomado) + _uiState.value.viajes,
                    mensajeExito = "Viaje #${viajeTomado.solicitudId} tomado correctamente."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo tomar el viaje."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun abrirEscanerQr() {
        if (_uiState.value.vehiculoDeBaja) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "No puedes iniciar viajes mientras tu vehículo esté dado de baja."
            )
            return
        }

        if (_uiState.value.viajes.any { it.estadoId == 2L }) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Ya tienes un viaje en curso."
            )
            return
        }

        if (_uiState.value.viajes.none { it.estadoId == 1L }) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "No tienes ningún viaje activo pendiente de recogida."
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            mostrandoEscanerQr = true,
            mostrandoBusquedaViajes = false,
            solicitudEnMapa = null,
            mensajeError = null,
            mensajeExito = null
        )
    }

    fun cerrarEscanerQr() {
        _uiState.value = _uiState.value.copy(
            mostrandoEscanerQr = false
        )
    }

    fun registrarErrorQr(mensaje: String) {
        _uiState.value = _uiState.value.copy(
            mostrandoEscanerQr = false,
            mensajeError = mensaje,
            mensajeExito = null
        )
    }

    fun confirmarRecogidaPorQr(conductorId: Long, contenidoQr: String) {
        val idEscaneado = contenidoQr.trim().toLongOrNull()
        if (idEscaneado == null) {
            _uiState.value = _uiState.value.copy(
                mostrandoEscanerQr = false,
                mensajeError = "El código QR leído no contiene un ID de viaje válido.",
                mensajeExito = null
            )
            return
        }

        val viajesAsignados = _uiState.value.viajes
            .filter { it.estadoId == 1L }
            .sortedWith(
                compareBy<ViajeResponse> { it.solicitud?.fecha ?: LocalDate.MAX }
                    .thenBy { it.solicitud?.hora }
            )

        val viajeCoincidente = viajesAsignados.firstOrNull { it.solicitudId == idEscaneado }
        if (viajeCoincidente == null) {
            _uiState.value = _uiState.value.copy(
                mostrandoEscanerQr = false,
                mensajeError = "Código QR rechazado: el ID #$idEscaneado no coincide con tu viaje activo.",
                mensajeExito = null
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            mostrandoEscanerQr = false
        )

        iniciarViajeConfirmado(
            conductorId = conductorId,
            viajeId = viajeCoincidente.id,
            idViajeVerificado = idEscaneado
        )
    }

    fun verRutaEnMapa(solicitud: SolicitudResponse?) {
        if (solicitud == null) return
        _uiState.value = _uiState.value.copy(
            solicitudEnMapa = solicitud,
            mensajeError = null,
            mensajeExito = null
        )
    }

    fun cerrarMapaRuta() {
        _uiState.value = _uiState.value.copy(solicitudEnMapa = null)
    }

    fun actualizarFiltrosHistorial(soloHoy: Boolean, texto: String) {
        _uiState.value = _uiState.value.copy(
            filtroHistorialSoloHoy = soloHoy,
            filtroHistorialTexto = texto.trim()
        )
    }

    fun limpiarFiltrosHistorial() {
        _uiState.value = _uiState.value.copy(
            filtroHistorialSoloHoy = false,
            filtroHistorialTexto = ""
        )
    }

    fun cargarDatos(conductorId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null
            )

            val detalle = conductorRepository.obtenerDetallePorId(conductorId)
            if (detalle == null) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    perfilHabilitado = false,
                    revisionPendiente = true,
                    viajes = emptyList()
                )
                return@launch
            }

            val patenteOriginal = detalle.vehiculoPatente ?: ""
            val deBaja = patenteOriginal.endsWith(AdminViewModel.SUFIJO_BAJA)
            val patenteLimpia = patenteOriginal.removeSuffix(AdminViewModel.SUFIJO_BAJA).trim()
            val descripcionModelo = "${detalle.marcaNombre ?: ""} ${detalle.modeloNombre ?: ""}".trim()

            val resultadoViajes = viajeRepository.sincronizarMios(conductorId)
            val listaViajes = resultadoViajes.getOrNull()

            if (listaViajes != null) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    perfilHabilitado = true,
                    revisionPendiente = false,
                    disponible = detalle.disponible,
                    numeroLicencia = detalle.numeroLicencia,
                    vehiculoPatente = patenteLimpia,
                    vehiculoModelo = descripcionModelo,
                    vehiculoDeBaja = deBaja,
                    viajes = listaViajes
                )
            } else {
                val error = resultadoViajes.exceptionOrNull()?.message
                    ?: "No se pudieron cargar los viajes."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    perfilHabilitado = true,
                    revisionPendiente = false,
                    disponible = detalle.disponible,
                    numeroLicencia = detalle.numeroLicencia,
                    vehiculoPatente = patenteLimpia,
                    vehiculoModelo = descripcionModelo,
                    vehiculoDeBaja = deBaja,
                    mensajeError = error
                )
            }
        }
    }

    fun cambiarDisponibilidad(conductorId: Long, nuevoEstado: Boolean) {
        if (nuevoEstado && _uiState.value.vehiculoDeBaja) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Tu vehículo asignado figura dado de baja por administración."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = conductorRepository.cambiarDisponibilidad(conductorId, nuevoEstado)
            val actualizado = resultado.getOrNull()

            if (actualizado != null) {
                val textoEstado = if (actualizado.disponible) "Disponible" else "En servicio / Ocupado"
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    disponible = actualizado.disponible,
                    mensajeExito = "Estado actualizado a $textoEstado."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo cambiar la disponibilidad."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    private fun iniciarViajeConfirmado(
        conductorId: Long,
        viajeId: Long,
        idViajeVerificado: Long
    ) {
        if (_uiState.value.vehiculoDeBaja) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "No puedes iniciar viajes mientras tu vehículo esté dado de baja."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = viajeRepository.iniciar(viajeId)
            val iniciado = resultado.getOrNull()

            if (iniciado != null) {
                val dispActualizada = conductorRepository
                    .cambiarDisponibilidad(conductorId, false)
                    .getOrNull()
                    ?.disponible ?: false

                val listaActualizada = _uiState.value.viajes.map { actual ->
                    if (actual.id == iniciado.id) iniciado else actual
                }
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    disponible = dispActualizada,
                    pestanaSeleccionada = 0,
                    viajes = listaActualizada,
                    mensajeExito = "QR #$idViajeVerificado verificado. Recogida confirmada y viaje iniciado."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo iniciar el viaje."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun finalizarViaje(conductorId: Long, viajeId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = viajeRepository.finalizar(viajeId)
            val finalizado = resultado.getOrNull()

            if (finalizado != null) {
                val volverDisponible = !_uiState.value.vehiculoDeBaja
                val dispActualizada = if (volverDisponible) {
                    conductorRepository
                        .cambiarDisponibilidad(conductorId, true)
                        .getOrNull()
                        ?.disponible ?: true
                } else {
                    false
                }

                val listaActualizada = _uiState.value.viajes.map { actual ->
                    if (actual.id == finalizado.id) finalizado else actual
                }
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    disponible = dispActualizada,
                    viajes = listaActualizada,
                    mensajeExito = "Viaje finalizado correctamente."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo finalizar el viaje."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }
}
