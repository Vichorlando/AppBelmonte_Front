package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.ConductorApiService
import com.example.movilbelmonte.dao.ConductorDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.model.Conductor
import com.example.movilbelmonte.model.ConductorRequest
import com.example.movilbelmonte.model.ConductorResponse
import com.example.movilbelmonte.model.DisponibilidadRequest
import kotlinx.coroutines.flow.Flow

class ConductorRepository(
    private val conductorDao: ConductorDao,
    private val conductorApi: ConductorApiService = RetrofitClient.conductorApi
) {

    val conductores: Flow<List<Conductor>> = conductorDao.obtenerTodos()
    val conductoresDisponibles: Flow<List<Conductor>> = conductorDao.obtenerDisponibles()

    suspend fun sincronizarDisponibles(): Result<List<ConductorResponse>> {
        return runCatching {
            val remotos = conductorApi.listarDisponibles()
            val entidades = remotos.map {
                Conductor(
                    id = it.id,
                    numeroLicencia = it.numeroLicencia,
                    disponible = it.disponible,
                    vehiculoId = it.vehiculoId
                )
            }
            conductorDao.insertarTodos(entidades)
            remotos
        }
    }

    suspend fun obtenerPorId(id: Long): Conductor? {
        return try {
            val remoto = conductorApi.obtener(id)
            val entidad = Conductor(
                id = remoto.id,
                numeroLicencia = remoto.numeroLicencia,
                disponible = remoto.disponible,
                vehiculoId = remoto.vehiculoId
            )
            conductorDao.insertar(entidad)
            entidad
        } catch (e: Exception) {
            conductorDao.obtenerPorId(id)
        }
    }

    suspend fun obtenerDetallePorId(id: Long): ConductorResponse? {
        return try {
            val remoto = conductorApi.obtener(id)
            conductorDao.insertar(
                Conductor(
                    id = remoto.id,
                    numeroLicencia = remoto.numeroLicencia,
                    disponible = remoto.disponible,
                    vehiculoId = remoto.vehiculoId
                )
            )
            remoto
        } catch (e: Exception) {
            val local = conductorDao.obtenerPorId(id) ?: return null
            ConductorResponse(
                id = local.id,
                numeroLicencia = local.numeroLicencia,
                disponible = local.disponible,
                vehiculoId = local.vehiculoId
            )
        }
    }

    suspend fun tienePerfilAprobado(id: Long): Boolean {
        return try {
            val remoto = conductorApi.obtener(id)
            conductorDao.insertar(
                Conductor(
                    id = remoto.id,
                    numeroLicencia = remoto.numeroLicencia,
                    disponible = remoto.disponible,
                    vehiculoId = remoto.vehiculoId
                )
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun crear(usuarioId: Long, solicitud: ConductorRequest): Result<ConductorResponse> {
        return runCatching {
            val creado = conductorApi.crear(usuarioId, solicitud)
            conductorDao.insertar(
                Conductor(
                    id = creado.id,
                    numeroLicencia = creado.numeroLicencia,
                    disponible = creado.disponible,
                    vehiculoId = creado.vehiculoId
                )
            )
            creado
        }
    }

    suspend fun cambiarDisponibilidad(id: Long, disponible: Boolean): Result<ConductorResponse> {
        return runCatching {
            val actualizado = conductorApi.cambiarDisponibilidad(
                id = id,
                solicitud = DisponibilidadRequest(disponible = disponible)
            )
            conductorDao.insertar(
                Conductor(
                    id = actualizado.id,
                    numeroLicencia = actualizado.numeroLicencia,
                    disponible = actualizado.disponible,
                    vehiculoId = actualizado.vehiculoId
                )
            )
            actualizado
        }
    }
}
