package com.example.movilbelmonte.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movilbelmonte.model.ConductorRequest
import com.example.movilbelmonte.model.ConductorResponse
import com.example.movilbelmonte.model.HistorialResponse
import com.example.movilbelmonte.model.Marca
import com.example.movilbelmonte.model.ModeloVehiculo
import com.example.movilbelmonte.model.ModeloVehiculoResponse
import com.example.movilbelmonte.model.SolicitudResponse
import com.example.movilbelmonte.model.Usuario
import com.example.movilbelmonte.model.Vehiculo
import com.example.movilbelmonte.model.VehiculoResponse
import com.example.movilbelmonte.model.ViajeResponse
import com.example.movilbelmonte.repository.ConductorRepository
import com.example.movilbelmonte.repository.HistorialEstadoRepository
import com.example.movilbelmonte.repository.MarcaRepository
import com.example.movilbelmonte.repository.ModeloVehiculoRepository
import com.example.movilbelmonte.repository.SolicitudTrasladoRepository
import com.example.movilbelmonte.repository.UsuarioRepository
import com.example.movilbelmonte.repository.VehiculoRepository
import com.example.movilbelmonte.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminUiState(
    val cargando: Boolean = false,
    val pestanaSeleccionada: Int = 0,
    val seccionFlotaSeleccionada: Int = 0,
    val solicitudesPendientes: List<SolicitudResponse> = emptyList(),
    val conductoresDisponibles: List<ConductorResponse> = emptyList(),
    val nuevosConductores: List<Usuario> = emptyList(),
    val viajes: List<ViajeResponse> = emptyList(),
    val viajeHistorialId: Long? = null,
    val historialViaje: List<HistorialResponse> = emptyList(),
    val marcas: List<Marca> = emptyList(),
    val modelos: List<ModeloVehiculoResponse> = emptyList(),
    val vehiculos: List<VehiculoResponse> = emptyList(),
    val mensajeExito: String? = null,
    val mensajeError: String? = null
)

class AdminViewModel(
    private val solicitudRepository: SolicitudTrasladoRepository,
    private val viajeRepository: ViajeRepository,
    private val historialRepository: HistorialEstadoRepository,
    private val conductorRepository: ConductorRepository,
    private val usuarioRepository: UsuarioRepository,
    private val marcaRepository: MarcaRepository,
    private val modeloRepository: ModeloVehiculoRepository,
    private val vehiculoRepository: VehiculoRepository,
    private val adminPrefs: SharedPreferences? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            marcaRepository.marcas.collect { listaMarcas ->
                _uiState.value = _uiState.value.copy(marcas = listaMarcas)
            }
        }
    }

    fun cambiarPestana(indice: Int) {
        _uiState.value = _uiState.value.copy(
            pestanaSeleccionada = indice,
            mensajeError = null,
            mensajeExito = null
        )
    }

    fun cambiarSeccionFlota(indice: Int) {
        _uiState.value = _uiState.value.copy(
            seccionFlotaSeleccionada = indice,
            mensajeError = null,
            mensajeExito = null
        )
    }

    fun cargarDatos() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null
            )

            marcaRepository.sincronizar()
            val modelos = modeloRepository.sincronizar().getOrNull() ?: _uiState.value.modelos
            val vehiculos = vehiculoRepository.sincronizar().getOrNull() ?: _uiState.value.vehiculos
            val disponibles = conductorRepository.sincronizarDisponibles().getOrNull()
                ?: _uiState.value.conductoresDisponibles

            val rechazados = obtenerIdsRechazados()
            val usuariosRolConductor = usuarioRepository.listarConductoresRegistrados()
            val candidatosPendientes = mutableListOf<Usuario>()
            for (usuario in usuariosRolConductor) {
                if (!rechazados.contains(usuario.id)) {
                    val aprobado = conductorRepository.tienePerfilAprobado(usuario.id)
                    if (!aprobado) {
                        candidatosPendientes.add(usuario)
                    }
                }
            }

            val resultadoPendientes = solicitudRepository.sincronizarTodas(estadoId = 1L)
            val resultadoViajes = viajeRepository.sincronizarTodos()

            val pendientes = resultadoPendientes.getOrNull()
            val listaViajes = resultadoViajes.getOrNull()

            if (pendientes != null && listaViajes != null) {
                val pendientesPorUrgencia = pendientes.sortedWith(
                    compareBy<SolicitudResponse> { it.fecha }.thenBy { it.hora }
                )
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    solicitudesPendientes = pendientesPorUrgencia,
                    viajes = listaViajes.sortedByDescending { it.id },
                    conductoresDisponibles = disponibles,
                    nuevosConductores = candidatosPendientes,
                    modelos = modelos,
                    vehiculos = vehiculos
                )
            } else {
                val error = resultadoPendientes.exceptionOrNull()?.message
                    ?: resultadoViajes.exceptionOrNull()?.message
                    ?: "No se pudieron sincronizar todos los datos."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    conductoresDisponibles = disponibles,
                    nuevosConductores = candidatosPendientes,
                    modelos = modelos,
                    vehiculos = vehiculos,
                    mensajeError = error
                )
            }
        }
    }

    fun asignarConductor(solicitudId: Long, conductorId: Long, adminId: Long) {
        if (conductorId <= 0L) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Selecciona un conductor disponible."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = viajeRepository.asignar(solicitudId, conductorId, adminId)
            val nuevoViaje = resultado.getOrNull()

            if (nuevoViaje != null) {
                val pendientesRestantes = _uiState.value.solicitudesPendientes.filter {
                    it.id != solicitudId
                }
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    solicitudesPendientes = pendientesRestantes,
                    viajes = listOf(nuevoViaje) + _uiState.value.viajes,
                    mensajeExito = "Conductor asignado correctamente."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo asignar el conductor."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun cancelarSolicitudEnEspera(solicitudId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = solicitudRepository.cancelar(solicitudId)
            if (resultado.isSuccess) {
                val restantes = _uiState.value.solicitudesPendientes.filter { it.id != solicitudId }
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    solicitudesPendientes = restantes,
                    mensajeExito = "Solicitud #$solicitudId cancelada por administración."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo cancelar la solicitud."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun reasignarConductor(viajeId: Long, nuevoConductorId: Long, adminId: Long) {
        if (nuevoConductorId <= 0L) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Selecciona un conductor para reasignar."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = viajeRepository.reasignar(viajeId, nuevoConductorId, adminId)
            val actualizado = resultado.getOrNull()

            if (actualizado != null) {
                val viajesActualizados = _uiState.value.viajes.map { actual ->
                    if (actual.id == actualizado.id) actualizado else actual
                }
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    viajes = viajesActualizados,
                    mensajeExito = "Viaje reasignado correctamente."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo reasignar el viaje."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun verHistorialViaje(viajeId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null
            )

            val resultado = historialRepository.sincronizarPorViaje(viajeId)
            val listaHistorial = resultado.getOrNull()

            if (listaHistorial != null) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    viajeHistorialId = viajeId,
                    historialViaje = listaHistorial
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo cargar el historial del viaje."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun cerrarHistorial() {
        _uiState.value = _uiState.value.copy(
            viajeHistorialId = null,
            historialViaje = emptyList()
        )
    }

    fun aceptarConductor(
        usuarioId: Long,
        numeroLicencia: String,
        vehiculoId: Long
    ) {
        if (usuarioId <= 0L || numeroLicencia.isBlank() || vehiculoId <= 0L) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Ingresa el número de licencia y asigna un vehículo activo."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = conductorRepository.crear(
                usuarioId = usuarioId,
                solicitud = ConductorRequest(
                    numeroLicencia = numeroLicencia.trim(),
                    vehiculoId = vehiculoId
                )
            )
            val aprobado = resultado.getOrNull()

            if (aprobado != null) {
                val candidatosRestantes = _uiState.value.nuevosConductores.filter {
                    it.id != usuarioId
                }
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    nuevosConductores = candidatosRestantes,
                    conductoresDisponibles = _uiState.value.conductoresDisponibles + aprobado,
                    mensajeExito = "Conductor aprobado y habilitado."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo aprobar al conductor."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun rechazarConductor(usuarioId: Long) {
        guardarIdRechazado(usuarioId)
        val candidatosRestantes = _uiState.value.nuevosConductores.filter { it.id != usuarioId }
        _uiState.value = _uiState.value.copy(
            nuevosConductores = candidatosRestantes,
            mensajeExito = "Solicitud de conductor rechazada.",
            mensajeError = null
        )
    }

    fun crearMarca(nombre: String) {
        if (nombre.isBlank()) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Ingresa el nombre de la marca."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = marcaRepository.crear(Marca(id = 0L, nombre = nombre.trim()))
            if (resultado.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeExito = "Marca registrada."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo crear la marca."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun crearModelo(nombre: String, marcaId: Long) {
        if (nombre.isBlank() || marcaId <= 0L) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Ingresa el nombre del modelo y selecciona una marca."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = modeloRepository.crear(
                ModeloVehiculo(id = 0L, nombre = nombre.trim(), marcaId = marcaId)
            )
            val creado = resultado.getOrNull()

            if (creado != null) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    modelos = _uiState.value.modelos + creado,
                    mensajeExito = "Modelo registrado."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo crear el modelo."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun crearVehiculo(patente: String, anioTexto: String, modeloId: Long) {
        val patenteLimpia = patente.trim().uppercase()
        if (patenteLimpia.isBlank() || modeloId <= 0L) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Ingresa la patente y selecciona un modelo."
            )
            return
        }

        val anio = if (anioTexto.isBlank()) {
            null
        } else {
            val numero = anioTexto.trim().toIntOrNull()
            if (numero == null) {
                _uiState.value = _uiState.value.copy(
                    mensajeError = "El año del vehículo debe ser numérico."
                )
                return
            }
            numero
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = vehiculoRepository.crear(
                Vehiculo(
                    id = 0L,
                    patente = patenteLimpia,
                    anio = anio,
                    modeloId = modeloId
                )
            )
            val creado = resultado.getOrNull()

            if (creado != null) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    vehiculos = _uiState.value.vehiculos + creado,
                    mensajeExito = "Vehículo registrado."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo crear el vehículo."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun cambiarEstadoBajaVehiculo(vehiculo: VehiculoResponse, darDeBaja: Boolean) {
        val patenteBase = vehiculo.patente.removeSuffix(SUFIJO_BAJA).trim()
        val nuevaPatente = if (darDeBaja) "$patenteBase$SUFIJO_BAJA" else patenteBase

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = vehiculoRepository.actualizar(
                id = vehiculo.id,
                vehiculo = Vehiculo(
                    id = vehiculo.id,
                    patente = nuevaPatente,
                    anio = vehiculo.anio,
                    modeloId = vehiculo.modeloId
                )
            )
            val actualizado = resultado.getOrNull()

            if (actualizado != null) {
                val listaActualizada = _uiState.value.vehiculos.map { actual ->
                    if (actual.id == actualizado.id) actualizado else actual
                }
                val mensaje = if (darDeBaja) {
                    "Vehículo $patenteBase dado de baja."
                } else {
                    "Vehículo $patenteBase reactivado."
                }
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    vehiculos = listaActualizada,
                    mensajeExito = mensaje
                )
            } else {
                val error = resultado.exceptionOrNull()?.message
                    ?: "No se pudo actualizar el estado del vehículo."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    private fun obtenerIdsRechazados(): Set<Long> {
        val guardados = adminPrefs?.getStringSet(CLAVE_RECHAZADOS, emptySet()) ?: emptySet()
        return guardados.mapNotNull { it.toLongOrNull() }.toSet()
    }

    private fun guardarIdRechazado(usuarioId: Long) {
        val actuales = adminPrefs?.getStringSet(CLAVE_RECHAZADOS, emptySet())?.toMutableSet()
            ?: mutableSetOf()
        actuales.add(usuarioId.toString())
        adminPrefs?.edit()?.putStringSet(CLAVE_RECHAZADOS, actuales)?.apply()
    }

    companion object {
        const val SUFIJO_BAJA = " [BAJA]"
        private const val CLAVE_RECHAZADOS = "conductores_rechazados"
    }
}
