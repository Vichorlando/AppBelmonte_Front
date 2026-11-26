package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.DireccionDao
import com.example.movilbelmonte.dao.PasajeroDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.dao.SolicitudTrasladoApiService
import com.example.movilbelmonte.dao.SolicitudTrasladoDao
import com.example.movilbelmonte.model.Direccion
import com.example.movilbelmonte.model.SolicitudRequest
import com.example.movilbelmonte.model.SolicitudResponse
import com.example.movilbelmonte.model.SolicitudTraslado
import kotlinx.coroutines.flow.Flow

class SolicitudTrasladoRepository(
    private val solicitudDao: SolicitudTrasladoDao,
    private val pasajeroDao: PasajeroDao,
    private val direccionDao: DireccionDao,
    private val solicitudApi: SolicitudTrasladoApiService = RetrofitClient.solicitudTrasladoApi
) {



    val todasLasSolicitudes: Flow<List<SolicitudTraslado>> = solicitudDao.obtenerTodas()

    fun obtenerPorSolicitante(solicitanteId: Long): Flow<List<SolicitudTraslado>> =
        solicitudDao.obtenerPorSolicitante(solicitanteId)

    fun obtenerPorEstado(estadoId: Long): Flow<List<SolicitudTraslado>> =
        solicitudDao.obtenerPorEstado(estadoId)


    suspend fun sincronizarMias(solicitanteId: Long): Result<List<SolicitudResponse>> {
        return runCatching {
            val remotas = solicitudApi.listarMias(solicitanteId)
            remotas.forEach { guardarEnCacheLocal(it) }
            remotas
        }
    }




    suspend fun sincronizarTodas(
        estadoId: Long? = null,
        fecha: String? = null
    ): Result<List<SolicitudResponse>> {
        return runCatching {
            val remotas = solicitudApi.listar(estado = estadoId, fecha = fecha)
            remotas.forEach { guardarEnCacheLocal(it) }
            remotas
        }
    }



    suspend fun obtenerPorId(id: Long): SolicitudTraslado? {
        return try {
            val remota = solicitudApi.obtener(id)
            guardarEnCacheLocal(remota)
        } catch (e: Exception) {
            solicitudDao.obtenerPorId(id)
        }
    }



    suspend fun crear(solicitud: SolicitudRequest): Result<SolicitudResponse> {
        return runCatching {
            val creada = solicitudApi.crear(solicitud)
            guardarEnCacheLocal(creada)
            creada
        }
    }

    suspend fun cancelar(id: Long): Result<SolicitudResponse> {
        return runCatching {
            val cancelada = solicitudApi.cancelar(id)
            guardarEnCacheLocal(cancelada)
            cancelada
        }
    }

    suspend fun marcarComoAsignada(id: Long): Result<SolicitudResponse> {
        return runCatching {
            val asignada = solicitudApi.asignar(id)
            guardarEnCacheLocal(asignada)
            asignada
        }
    }


    suspend fun guardarEnCacheLocal(remota: SolicitudResponse): SolicitudTraslado {
        remota.pasajero?.let { pasajero ->
            pasajeroDao.insertar(pasajero)
        }

        remota.origen?.let { orig ->
            direccionDao.insertar(
                Direccion(
                    id = orig.id,
                    calle = orig.calle,
                    latitud = orig.latitud,
                    longitud = orig.longitud,
                    comunaId = orig.comunaId
                )
            )
        }

        remota.destino?.let { dest ->
            direccionDao.insertar(
                Direccion(
                    id = dest.id,
                    calle = dest.calle,
                    latitud = dest.latitud,
                    longitud = dest.longitud,
                    comunaId = dest.comunaId
                )
            )
        }

        val entidad = SolicitudTraslado(
            id = remota.id,
            fecha = remota.fecha,
            hora = remota.hora,
            numeroVuelo = remota.numeroVuelo,
            observaciones = remota.observaciones,
            fechaCreacion = remota.fechaCreacion,
            solicitanteId = remota.solicitanteId,
            pasajeroId = remota.pasajero?.id ?: 0L,
            origenId = remota.origen?.id ?: 0L,
            destinoId = remota.destino?.id ?: 0L,
            estadoId = remota.estadoId
        )
        solicitudDao.insertar(entidad)
        return entidad
    }
}