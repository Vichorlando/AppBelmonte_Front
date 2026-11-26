package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.EstadoSolicitudApiService
import com.example.movilbelmonte.dao.EstadoSolicitudDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.model.EstadoSolicitud
import kotlinx.coroutines.flow.Flow

class EstadoSolicitudRepository(
    private val estadoSolicitudDao: EstadoSolicitudDao,
    private val estadoSolicitudApi: EstadoSolicitudApiService = RetrofitClient.estadoSolicitudApi
) {

    val estadosSolicitud: Flow<List<EstadoSolicitud>> = estadoSolicitudDao.obtenerTodos()

    suspend fun sincronizar(): Result<Unit> {
        return runCatching {
            val remotos = estadoSolicitudApi.listar()
            estadoSolicitudDao.insertarTodos(remotos)
        }
    }

    suspend fun obtenerPorId(id: Long): EstadoSolicitud? {
        return try {
            val remoto = estadoSolicitudApi.obtener(id)
            estadoSolicitudDao.insertar(remoto)
            remoto
        } catch (e: Exception) {
            estadoSolicitudDao.obtenerPorId(id)
        }
    }

    suspend fun obtenerPorNombre(nombre: String): EstadoSolicitud? {
        return runCatching {
            val remoto = estadoSolicitudApi.obtenerPorNombre(nombre)
            estadoSolicitudDao.insertar(remoto)
            remoto
        }.getOrNull()
    }

    suspend fun crear(estado: EstadoSolicitud): Result<EstadoSolicitud> {
        return runCatching {
            val creado = estadoSolicitudApi.crear(estado)
            estadoSolicitudDao.insertar(creado)
            creado
        }
    }

    suspend fun actualizar(id: Long, estado: EstadoSolicitud): Result<EstadoSolicitud> {
        return runCatching {
            val actualizado = estadoSolicitudApi.actualizar(id, estado)
            estadoSolicitudDao.insertar(actualizado)
            actualizado
        }
    }
}
