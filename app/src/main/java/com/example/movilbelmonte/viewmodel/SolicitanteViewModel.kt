package com.example.movilbelmonte.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movilbelmonte.model.ComunaResponse
import com.example.movilbelmonte.model.DireccionDatos
import com.example.movilbelmonte.model.PasajeroDatos
import com.example.movilbelmonte.model.SolicitudRequest
import com.example.movilbelmonte.model.SolicitudResponse
import com.example.movilbelmonte.repository.ComunaRepository
import com.example.movilbelmonte.repository.SolicitudTrasladoRepository
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SolicitanteUiState(
    val cargando: Boolean = false,
    val mostrandoFormulario: Boolean = false,
    val solicitudes: List<SolicitudResponse> = emptyList(),
    val comunas: List<ComunaResponse> = emptyList(),
    val mensajeExito: String? = null,
    val mensajeError: String? = null
)

class SolicitanteViewModel(
    private val solicitudRepository: SolicitudTrasladoRepository,
    private val comunaRepository: ComunaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SolicitanteUiState())
    val uiState: StateFlow<SolicitanteUiState> = _uiState.asStateFlow()

    fun abrirFormulario() {
        _uiState.value = _uiState.value.copy(
            mostrandoFormulario = true,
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

    fun cargarDatos(solicitanteId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null
            )

            val resultadoComunas = comunaRepository.sincronizar()
            val comunasCargadas = resultadoComunas.getOrNull() ?: _uiState.value.comunas

            val resultadoSolicitudes = solicitudRepository.sincronizarMias(solicitanteId)
            val listaSolicitudes = resultadoSolicitudes.getOrNull()

            if (listaSolicitudes != null) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    comunas = comunasCargadas,
                    solicitudes = listaSolicitudes.sortedByDescending { it.id }
                )
            } else {
                val error = resultadoSolicitudes.exceptionOrNull()?.message
                    ?: "No se pudieron cargar las solicitudes."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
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
                latitud = 0.0,
                longitud = 0.0,
                comunaId = origenComunaId
            ),
            destino = DireccionDatos(
                calle = destinoCalle.trim(),
                latitud = 0.0,
                longitud = 0.0,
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
                    solicitudes = listOf(creada) + _uiState.value.solicitudes,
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