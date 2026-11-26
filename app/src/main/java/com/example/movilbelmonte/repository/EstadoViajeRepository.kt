package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.EstadoViajeApiService
import com.example.movilbelmonte.dao.EstadoViajeDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.model.EstadoViaje
import kotlinx.coroutines.flow.Flow

class EstadoViajeRepository(
    private val estadoViajeDao: EstadoViajeDao,
    private val estadoViajeApi: EstadoViajeApiService = RetrofitClient.estadoViajeApi
) {

    val estadosViaje: Flow<List<EstadoViaje>> = estadoViajeDao.obtenerTodos()

    suspend fun sincronizar(): Result<Unit> {
        return runCatching {
            val remotos = estadoViajeApi.listar()
            estadoViajeDao.insertarTodos(remotos)
        }
    }

    suspend fun obtenerPorId(id: Long): EstadoViaje? {
        return try {
            val remoto = estadoViajeApi.obtener(id)
            estadoViajeDao.insertar(remoto)
            remoto
        } catch (e: Exception) {
            estadoViajeDao.obtenerPorId(id)
        }
    }

    suspend fun obtenerPorNombre(nombre: String): EstadoViaje? {
        return runCatching {
            val remoto = estadoViajeApi.obtenerPorNombre(nombre)
            estadoViajeDao.insertar(remoto)
            remoto
        }.getOrNull()
    }

    suspend fun crear(estado: EstadoViaje): Result<EstadoViaje> {
        return runCatching {
            val creado = estadoViajeApi.crear(estado)
            estadoViajeDao.insertar(creado)
            creado
        }
    }

    suspend fun actualizar(id: Long, estado: EstadoViaje): Result<EstadoViaje> {
        return runCatching {
            val actualizado = estadoViajeApi.actualizar(id, estado)
            estadoViajeDao.insertar(actualizado)
            actualizado
        }
    }
}
