package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.dao.ViajeApiService
import com.example.movilbelmonte.dao.ViajeDao
import com.example.movilbelmonte.model.AsignacionRequest
import com.example.movilbelmonte.model.ReasignacionRequest
import com.example.movilbelmonte.model.Viaje
import com.example.movilbelmonte.model.ViajeResponse
import kotlinx.coroutines.flow.Flow

class ViajeRepository (
    private val viajeDao: ViajeDao,
    private val solicitudRepository: SolicitudTrasladoRepository,
    private val viajeApi: ViajeApiService = RetrofitClient.viajeApi
) {


    val todosLosViajes: Flow<List<Viaje>> = viajeDao.obtenerTodos()

    fun obtenerPorConductor(conductorId: Long): Flow<List<Viaje>> =
        viajeDao.obtenerPorConductor(conductorId)

    fun obtenerPorEstado(estadoId: Long): Flow<List<Viaje>> =
        viajeDao.obtenerPorEstado(estadoId)


    suspend fun sincronizarTodos(fecha: String? = null): Result<List<ViajeResponse>> {
        return runCatching {
            val remotos = viajeApi.listar(fecha)
            remotos.forEach { guardarEnCacheLocal(it) }
            remotos
        }
    }

    suspend fun sincronizarMios(conductorId: Long): Result<List<ViajeResponse>> {
        return runCatching {
            val remotos = viajeApi.listarMios(conductorId)
            remotos.forEach { guardarEnCacheLocal(it) }
            remotos
        }
    }

    suspend fun sincronizarHoy(conductorId: Long): Result<List<ViajeResponse>> {
        return runCatching {
            val remotos = viajeApi.listarHoy(conductorId)
            remotos.forEach { guardarEnCacheLocal(it) }
            remotos
        }
    }


    suspend fun obtenerPorId(id: Long): Viaje? {
        return try {
            val remoto = viajeApi.obtener(id)
            guardarEnCacheLocal(remoto)
        } catch (e: Exception) {
            viajeDao.obtenerPorId(id)
        }
    }

    suspend fun obtenerPorSolicitudLocal(solicitudId: Long): Viaje? =
        viajeDao.obtenerPorSolicitud(solicitudId)


    suspend fun asignar(
        solicitudId: Long,
        conductorId: Long,
        asignadoPorId: Long
    ): Result<ViajeResponse> {
        return runCatching {
            val creado = viajeApi.asignar(
                AsignacionRequest(
                    solicitudId = solicitudId,
                    conductorId = conductorId,
                    asignadoPorId = asignadoPorId
                )
            )
            guardarEnCacheLocal(creado)
            creado
        }
    }

    suspend fun reasignar(
        viajeId: Long,
        nuevoConductorId: Long,
        asignadoPorId: Long
    ): Result<ViajeResponse> {
        return runCatching {
            val actualizado = viajeApi.reasignar(
                id = viajeId,
                solicitud = ReasignacionRequest(
                    conductorId = nuevoConductorId,
                    asignadoPorId = asignadoPorId
                )
            )
            guardarEnCacheLocal(actualizado)
            actualizado
        }
    }


    suspend fun iniciar(viajeId: Long): Result<ViajeResponse> {
        return runCatching {
            val iniciado = viajeApi.iniciar(viajeId)
            guardarEnCacheLocal(iniciado)
            iniciado
        }
    }

    suspend fun finalizar(viajeId: Long): Result<ViajeResponse> {
        return runCatching {
            val finalizado = viajeApi.finalizar(viajeId)
            guardarEnCacheLocal(finalizado)
            finalizado
        }
    }


    private suspend fun guardarEnCacheLocal(remoto: ViajeResponse): Viaje {
        remoto.solicitud?.let { solicitudAnidada ->
            solicitudRepository.guardarEnCacheLocal(solicitudAnidada)
        }

        val entidad = Viaje(
            id = remoto.id,
            fechaAsignacion = remoto.fechaAsignacion,
            horaInicioReal = remoto.horaInicioReal,
            horaFinReal = remoto.horaFinReal,
            solicitudId = remoto.solicitudId,
            conductorId = remoto.conductorId,
            asignadoPorId = remoto.asignadoPorId,
            estadoId = remoto.estadoId
        )
        viajeDao.insertar(entidad)
        return entidad
    }
}