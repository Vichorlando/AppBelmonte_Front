package com.example.movilbelmonte.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movilbelmonte.model.ViajeResponse
import com.example.movilbelmonte.repository.ConductorRepository
import com.example.movilbelmonte.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ConductorUiState(
    val cargando: Boolean = false,
    val perfilHabilitado: Boolean = false,
    val disponible: Boolean = false,
    val soloViajesDeHoy: Boolean = true,
    val viajes: List<ViajeResponse> = emptyList(),
    val mensajeExito: String? = null,
    val mensajeError: String? = null
)

class ConductorViewModel(
    private val conductorRepository: ConductorRepository,
    private val viajeRepository: ViajeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConductorUiState())
    val uiState: StateFlow<ConductorUiState> = _uiState.asStateFlow()

    fun cargarDatos(conductorId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null
            )

            val perfil = conductorRepository.obtenerPorId(conductorId)
            if (perfil == null) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    perfilHabilitado = false,
                    viajes = emptyList(),
                    mensajeError = "Tu perfil de conductor aún no está habilitado por un administrador."
                )
                return@launch
            }

            val resultadoViajes = if (_uiState.value.soloViajesDeHoy) {
                viajeRepository.sincronizarHoy(conductorId)
            } else {
                viajeRepository.sincronizarMios(conductorId)
            }

            val listaViajes = resultadoViajes.getOrNull()
            if (listaViajes != null) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    perfilHabilitado = true,
                    disponible = perfil.disponible,
                    viajes = listaViajes.sortedByDescending { it.id }
                )
            } else {
                val error = resultadoViajes.exceptionOrNull()?.message
                    ?: "No se pudieron cargar los viajes."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    perfilHabilitado = true,
                    disponible = perfil.disponible,
                    mensajeError = error
                )
            }
        }
    }

    fun cambiarFiltroViajes(conductorId: Long, soloHoy: Boolean) {
        _uiState.value = _uiState.value.copy(
            soloViajesDeHoy = soloHoy,
            mensajeError = null,
            mensajeExito = null
        )
        cargarDatos(conductorId)
    }

    fun cambiarDisponibilidad(conductorId: Long, nuevoEstado: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = conductorRepository.cambiarDisponibilidad(conductorId, nuevoEstado)
            val actualizado = resultado.getOrNull()

            if (actualizado != null) {
                val textoEstado = if (actualizado.disponible) "Disponible" else "Ocupado"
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

    fun iniciarViaje(viajeId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = viajeRepository.iniciar(viajeId)
            val iniciado = resultado.getOrNull()

            if (iniciado != null) {
                val listaActualizada = _uiState.value.viajes.map { actual ->
                    if (actual.id == iniciado.id) iniciado else actual
                }
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    viajes = listaActualizada,
                    mensajeExito = "Viaje iniciado."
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

    fun finalizarViaje(viajeId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = viajeRepository.finalizar(viajeId)
            val finalizado = resultado.getOrNull()

            if (finalizado != null) {
                val listaActualizada = _uiState.value.viajes.map { actual ->
                    if (actual.id == finalizado.id) finalizado else actual
                }
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    viajes = listaActualizada,
                    mensajeExito = "Viaje finalizado."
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