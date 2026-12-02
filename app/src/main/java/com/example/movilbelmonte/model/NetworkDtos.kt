package com.example.movilbelmonte.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import com.google.gson.annotations.SerializedName


data class LoginRequest(
    val correo: String,
    val contrasena: String
)

data class LoginResponse(
    val id: Long,
    val rolId: Long,
    val rolNombre: String,
    val nombre: String
)

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val telefono: String? = null,
    val rolId: Long
)

data class UsuarioResponse(
    val id: Long,
    val nombre: String,
    val correo: String,
    val telefono: String? = null,
    val activo: Boolean,
    val rolId: Long,
    val rolNombre: String? = null
)

data class ModeloVehiculoResponse(
    val id: Long,
    val nombre: String,
    val marcaId: Long,
    val marcaNombre: String? = null
)

data class VehiculoResponse(
    val id: Long,
    val patente: String,
    val anio: Int? = null,
    val modeloId: Long,
    val modeloNombre: String? = null,
    val marcaNombre: String? = null
)

data class ConductorRequest(
    val numeroLicencia: String,
    val vehiculoId: Long
)

data class DisponibilidadRequest(
    val disponible: Boolean
)

data class ConductorResponse(
    val id: Long,
    val numeroLicencia: String,
    val disponible: Boolean,
    val vehiculoId: Long,
    val vehiculoPatente: String? = null,
    val modeloNombre: String? = null,
    val marcaNombre: String? = null
)


data class ComunaResponse(
    val id: Long,
    val nombre: String,
    val regionId: Long,
    val regionNombre: String? = null
)

data class DireccionDatos(
    val calle: String,
    val latitud: Double,
    val longitud: Double,
    val comunaId: Long
)

data class DireccionResponse(
    val id: Long,
    val calle: String,
    val latitud: Double,
    val longitud: Double,
    val comunaId: Long,
    val comunaNombre: String? = null,
    val regionId: Long? = null,
    val regionNombre: String? = null
)


data class PasajeroDatos(
    val nombre: String,
    val telefono: String? = null
)

data class SolicitudRequest(
    val fecha: LocalDate,
    val hora: LocalTime,
    val numeroVuelo: String? = null,
    val observaciones: String? = null,
    val pasajero: PasajeroDatos,
    val origen: DireccionDatos,
    val destino: DireccionDatos,
    val solicitanteId: Long
)

data class SolicitudResponse(
    val id: Long,
    val fecha: LocalDate,
    val hora: LocalTime,
    val numeroVuelo: String? = null,
    val observaciones: String? = null,
    val fechaCreacion: LocalDateTime,
    val estadoId: Long,
    val estadoNombre: String? = null,
    val solicitanteId: Long,
    val pasajero: Pasajero? = null,
    val origen: DireccionResponse? = null,
    val destino: DireccionResponse? = null
)

data class AsignacionRequest(
    val solicitudId: Long,
    val conductorId: Long,
    val asignadoPorId: Long
)

data class ReasignacionRequest(
    val conductorId: Long,
    val asignadoPorId: Long
)

data class ViajeResponse(
    val id: Long,
    val fechaAsignacion: LocalDateTime,
    val horaInicioReal: LocalDateTime? = null,
    val horaFinReal: LocalDateTime? = null,
    val solicitudId: Long,
    val conductorId: Long,
    val asignadoPorId: Long,
    val estadoId: Long,
    val estadoNombre: String? = null,
    val solicitud: SolicitudResponse? = null
)

data class HistorialResponse(
    val id: Long,
    val fechaHora: LocalDateTime,
    val detalle: String? = null,
    val viajeId: Long,
    val estadoAnteriorId: Long? = null,
    val estadoAnteriorNombre: String? = null,
    val estadoNuevoId: Long,
    val estadoNuevoNombre: String? = null,
    val cambiadoPorId: Long
)


//Estos son para la API de los Mapas
//@Serialized es para mapear el formato
data class NominatimAddress(
    val road: String? = null,
    @SerializedName("house_number")
    val houseNumber: String? = null,
    val suburb: String? = null,
    @SerializedName("city_district")
    val cityDistrict: String? = null,
    val municipality: String? = null,
    val town: String? = null,
    val city: String? = null
)


data class NominatimResponse(
    val name: String? = null,
    @SerializedName("display_name")
    val displayName: String? = null,
    val address: NominatimAddress? = null
)

data class LugarMapa(
    val calle: String,
    val comunaDetectada: String? = null,
    val latitud: Double,
    val longitud: Double
)