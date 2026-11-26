package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.ModeloVehiculoApiService
import com.example.movilbelmonte.dao.ModeloVehiculoDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.model.ModeloVehiculo
import com.example.movilbelmonte.model.ModeloVehiculoResponse
import kotlinx.coroutines.flow.Flow

class ModeloVehiculoRepository(
    private val modeloVehiculoDao: ModeloVehiculoDao,
    private val modeloVehiculoApi: ModeloVehiculoApiService = RetrofitClient.modeloVehiculoApi
) {

    val modelos: Flow<List<ModeloVehiculo>> = modeloVehiculoDao.obtenerTodos()

    fun obtenerPorMarca(marcaId: Long): Flow<List<ModeloVehiculo>> =
        modeloVehiculoDao.obtenerPorMarca(marcaId)

    suspend fun sincronizar(marcaId: Long? = null): Result<List<ModeloVehiculoResponse>> {
        return runCatching {
            val remotos = modeloVehiculoApi.listar(marcaId)
            val entidades = remotos.map {
                ModeloVehiculo(id = it.id, nombre = it.nombre, marcaId = it.marcaId)
            }
            modeloVehiculoDao.insertarTodos(entidades)
            remotos
        }
    }

    suspend fun obtenerPorId(id: Long): ModeloVehiculo? {
        return try {
            val remoto = modeloVehiculoApi.obtener(id)
            val entidad = ModeloVehiculo(id = remoto.id, nombre = remoto.nombre, marcaId = remoto.marcaId)
            modeloVehiculoDao.insertar(entidad)
            entidad
        } catch (e: Exception) {
            modeloVehiculoDao.obtenerPorId(id)
        }
    }

    suspend fun crear(modelo: ModeloVehiculo): Result<ModeloVehiculoResponse> {
        return runCatching {
            val creado = modeloVehiculoApi.crear(modelo)
            modeloVehiculoDao.insertar(
                ModeloVehiculo(id = creado.id, nombre = creado.nombre, marcaId = creado.marcaId)
            )
            creado
        }
    }

    suspend fun actualizar(id: Long, modelo: ModeloVehiculo): Result<ModeloVehiculoResponse> {
        return runCatching {
            val actualizado = modeloVehiculoApi.actualizar(id, modelo)
            modeloVehiculoDao.insertar(
                ModeloVehiculo(id = actualizado.id, nombre = actualizado.nombre, marcaId = actualizado.marcaId)
            )
            actualizado
        }
    }
}
