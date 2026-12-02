package com.example.movilbelmonte.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movilbelmonte.model.ComunaResponse
import com.example.movilbelmonte.model.DireccionDatos
import com.example.movilbelmonte.model.PasajeroDatos
import com.example.movilbelmonte.model.SolicitudRequest
import com.example.movilbelmonte.model.SolicitudResponse
import com.example.movilbelmonte.repository.ComunaRepository
import com.example.movilbelmonte.repository.DireccionRepository
import com.example.movilbelmonte.repository.SolicitudTrasladoRepository
import com.example.movilbelmonte.repository.UsuarioRepository
import java.text.Normalizer
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SolicitanteUiState(
    val cargando: Boolean = false,
    val mostrandoFormulario: Boolean = false,
    val mostrandoMapaCompleto: Boolean = false,
    val idViajeQrVisible: Long? = null,
    val solicitudes: List<SolicitudResponse> = emptyList(),
    val comunas: List<ComunaResponse> = emptyList(),
    val miNombre: String = "",
    val miTelefono: String = "",
    val filtroEstadoId: Long? = null,
    val filtroSoloHoy: Boolean = false,
    val filtroComunaId: Long = 0L,
    val filtroTexto: String = "",
    val origenCalleInicial: String = "",
    val origenComunaInicialId: Long = 0L,
    val origenLatitud: Double = 0.0,
    val origenLongitud: Double = 0.0,
    val destinoCalleInicial: String = "",
    val destinoComunaInicialId: Long = 0L,
    val destinoLatitud: Double = 0.0,
    val destinoLongitud: Double = 0.0,
    val mensajeExito: String? = null,
    val mensajeError: String? = null
)

class SolicitanteViewModel(
    private val solicitudRepository: SolicitudTrasladoRepository,
    private val comunaRepository: ComunaRepository,
    private val direccionRepository: DireccionRepository,
    private val usuarioRepository: UsuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SolicitanteUiState())
    val uiState: StateFlow<SolicitanteUiState> = _uiState.asStateFlow()

    fun abrirFormulario() {
        _uiState.value = _uiState.value.copy(
            mostrandoFormulario = true,
            mostrandoMapaCompleto = false,
            mensajeError = null,
            mensajeExito = null
        )
    }

    fun cerrarFormulario() {
        _uiState.value = _uiState.value.copy(
            mostrandoFormulario = false,
            mensajeError = null,
            mensajeExito = null
        )
    }

    fun abrirMapaCompleto() {
        _uiState.value = _uiState.value.copy(
            mostrandoMapaCompleto = true,
            mensajeError = null,
            mensajeExito = null
        )
    }

    fun cerrarMapaCompleto() {
        _uiState.value = _uiState.value.copy(
            mostrandoMapaCompleto = false
        )
    }

    fun mostrarQrViaje(idViaje: Long) {
        _uiState.value = _uiState.value.copy(
            idViajeQrVisible = idViaje
        )
    }

    fun cerrarQrViaje() {
        _uiState.value = _uiState.value.copy(
            idViajeQrVisible = null
        )
    }

    fun actualizarFiltros(
        estadoId: Long?,
        soloHoy: Boolean,
        comunaId: Long,
        texto: String
    ) {
        _uiState.value = _uiState.value.copy(
            filtroEstadoId = estadoId,
            filtroSoloHoy = soloHoy,
            filtroComunaId = comunaId,
            filtroTexto = texto.trim()
        )
    }

    fun limpiarFiltros() {
        _uiState.value = _uiState.value.copy(
            filtroEstadoId = null,
            filtroSoloHoy = false,
            filtroComunaId = 0L,
            filtroTexto = ""
        )
    }

    fun seleccionarPuntoMapa(
        latitud: Double,
        longitud: Double,
        esDestino: Boolean
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mostrandoMapaCompleto = false,
                mensajeError = null,
                mensajeExito = null
            )

            val lugar = direccionRepository.obtenerLugarPorCoordenadas(latitud, longitud)
            val comunaId = buscarComunaCoincidente(lugar.comunaDetectada)

            if (esDestino) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    destinoCalleInicial = lugar.calle,
                    destinoComunaInicialId = if (comunaId > 0L) comunaId else _uiState.value.destinoComunaInicialId,
                    destinoLatitud = lugar.latitud,
                    destinoLongitud = lugar.longitud,
                    mostrandoFormulario = true
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    origenCalleInicial = lugar.calle,
                    origenComunaInicialId = if (comunaId > 0L) comunaId else _uiState.value.origenComunaInicialId,
                    origenLatitud = lugar.latitud,
                    origenLongitud = lugar.longitud,
                    mostrandoFormulario = true
                )
            }
        }
    }

    private fun buscarComunaCoincidente(zonaDetectada: String?): Long {
        if (zonaDetectada.isNullOrBlank()) return 0L
        val zonaLimpia = limpiarTexto(zonaDetectada)
        val coincidencia = _uiState.value.comunas.firstOrNull { comuna ->
            zonaLimpia.contains(limpiarTexto(comuna.nombre))
        }
        return coincidencia?.id ?: 0L
    }

    private fun limpiarTexto(texto: String): String {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()
    }

    fun cargarDatos(solicitanteId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null
            )

            val perfil = usuarioRepository.obtenerPorId(solicitanteId)
            val nombrePropio = perfil?.nombre ?: _uiState.value.miNombre
            val telefonoPropio = perfil?.telefono ?: _uiState.value.miTelefono

            val resultadoComunas = comunaRepository.sincronizar()
            val comunasCargadas = resultadoComunas.getOrNull() ?: _uiState.value.comunas

            val resultadoSolicitudes = solicitudRepository.sincronizarMias(solicitanteId)
            val listaSolicitudes = resultadoSolicitudes.getOrNull()

            if (listaSolicitudes != null) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    miNombre = nombrePropio,
                    miTelefono = telefonoPropio,
                    comunas = comunasCargadas,
                    solicitudes = listaSolicitudes.sortedByDescending { it.id }
                )
            } else {
                val error = resultadoSolicitudes.exceptionOrNull()?.message
                    ?: "No se pudieron cargar las solicitudes."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    miNombre = nombrePropio,
                    miTelefono = telefonoPropio,
                    comunas = comunasCargadas,
                    mensajeError = error
                )
            }
        }
    }

    fun crearSolicitud(
        solicitanteId: Long,
        fechaTexto: String,
        horaTexto: String,
        pasajeroNombre: String,
        pasajeroTelefono: String,
        origenCalle: String,
        origenComunaId: Long,
        destinoCalle: String,
        destinoComunaId: Long,
        numeroVuelo: String,
        observaciones: String
    ) {
        if (
            fechaTexto.isBlank() ||
            horaTexto.isBlank() ||
            pasajeroNombre.isBlank() ||
            origenCalle.isBlank() ||
            destinoCalle.isBlank() ||
            origenComunaId <= 0L ||
            destinoComunaId <= 0L
        ) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Completa fecha, hora, pasajero, origen y destino."
            )
            return
        }

        val fecha = try {
            LocalDate.parse(fechaTexto.trim())
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Formato de fecha inválido. Usa AAAA-MM-DD."
            )
            return
        }

        val hora = try {
            LocalTime.parse(horaTexto.trim())
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Formato de hora inválido. Usa HH:MM."
            )
            return
        }

        val estadoActual = _uiState.value
        val nuevaSolicitud = SolicitudRequest(
            fecha = fecha,
            hora = hora,
            numeroVuelo = if (numeroVuelo.isBlank()) null else numeroVuelo.trim(),
            observaciones = if (observaciones.isBlank()) null else observaciones.trim(),
            pasajero = PasajeroDatos(
                nombre = pasajeroNombre.trim(),
                telefono = if (pasajeroTelefono.isBlank()) null else pasajeroTelefono.trim()
            ),
            origen = DireccionDatos(
                calle = origenCalle.trim(),
                latitud = estadoActual.origenLatitud,
                longitud = estadoActual.origenLongitud,
                comunaId = origenComunaId
            ),
            destino = DireccionDatos(
                calle = destinoCalle.trim(),
                latitud = estadoActual.destinoLatitud,
                longitud = estadoActual.destinoLongitud,
                comunaId = destinoComunaId
            ),
            solicitanteId = solicitanteId
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = solicitudRepository.crear(nuevaSolicitud)
            val creada = resultado.getOrNull()

            if (creada != null) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mostrandoFormulario = false,
                    idViajeQrVisible = creada.id,
                    solicitudes = listOf(creada) + _uiState.value.solicitudes,
                    origenCalleInicial = "",
                    origenComunaInicialId = 0L,
                    origenLatitud = 0.0,
                    origenLongitud = 0.0,
                    destinoCalleInicial = "",
                    destinoComunaInicialId = 0L,
                    destinoLatitud = 0.0,
                    destinoLongitud = 0.0,
                    mensajeExito = "Solicitud creada correctamente."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo crear la solicitud."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun cancelarSolicitud(solicitudId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = solicitudRepository.cancelar(solicitudId)
            val cancelada = resultado.getOrNull()

            if (cancelada != null) {
                val listaActualizada = _uiState.value.solicitudes.map { actual ->
                    if (actual.id == cancelada.id) cancelada else actual
                }
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    solicitudes = listaActualizada,
                    mensajeExito = "Solicitud cancelada."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "Solo se pueden cancelar solicitudes pendientes."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }
}
