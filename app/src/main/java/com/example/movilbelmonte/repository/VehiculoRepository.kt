package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.dao.VehiculoApiService
import com.example.movilbelmonte.dao.VehiculoDao
import com.example.movilbelmonte.model.Vehiculo
import com.example.movilbelmonte.model.VehiculoResponse
import kotlinx.coroutines.flow.Flow

class VehiculoRepository(
    private val vehiculoDao: VehiculoDao,
    private val vehiculoApi: VehiculoApiService = RetrofitClient.vehiculoApi
) {

    val vehiculos: Flow<List<Vehiculo>> = vehiculoDao.obtenerTodos()

    fun obtenerPorModelo(modeloId: Long): Flow<List<Vehiculo>> =
        vehiculoDao.obtenerPorModelo(modeloId)

    suspend fun sincronizar(): Result<List<VehiculoResponse>> {
        return runCatching {
            val remotos = vehiculoApi.listar()
            val entidades = remotos.map {
                Vehiculo(id = it.id, patente = it.patente, anio = it.anio, modeloId = it.modeloId)
            }
            vehiculoDao.insertarTodos(entidades)
            remotos
        }
    }

    suspend fun obtenerPorId(id: Long): Vehiculo? {
        return try {
            val remoto = vehiculoApi.obtener(id)
            val entidad = Vehiculo(
                id = remoto.id,
                patente = remoto.patente,
                anio = remoto.anio,
                modeloId = remoto.modeloId
            )
            vehiculoDao.insertar(entidad)
            entidad
        } catch (e: Exception) {
            vehiculoDao.obtenerPorId(id)
        }
    }

    suspend fun crear(vehiculo: Vehiculo): Result<VehiculoResponse> {
        return runCatching {
            val creado = vehiculoApi.crear(vehiculo)
            vehiculoDao.insertar(
                Vehiculo(
                    id = creado.id,
                    patente = creado.patente,
                    anio = creado.anio,
                    modeloId = creado.modeloId
                )
            )
            creado
        }
    }

    suspend fun actualizar(id: Long, vehiculo: Vehiculo): Result<VehiculoResponse> {
        return runCatching {
            val actualizado = vehiculoApi.actualizar(id, vehiculo)
            vehiculoDao.insertar(
                Vehiculo(
                    id = actualizado.id,
                    patente = actualizado.patente,
                    anio = actualizado.anio,
                    modeloId = actualizado.modeloId
                )
            )
            actualizado
        }
    }
}
