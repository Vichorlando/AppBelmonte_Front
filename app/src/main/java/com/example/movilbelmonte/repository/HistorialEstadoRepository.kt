package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.HistorialEstadoApiService
import com.example.movilbelmonte.dao.HistorialEstadoDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.model.HistorialEstado
import com.example.movilbelmonte.model.HistorialResponse
import kotlinx.coroutines.flow.Flow

class HistorialEstadoRepository(
    private val historialDao: HistorialEstadoDao,
    private val historialApi: HistorialEstadoApiService = RetrofitClient.historialEstadoApi
) {

    fun obtenerPorViaje(viajeId: Long): Flow<List<HistorialEstado>> =
        historialDao.obtenerPorViaje(viajeId)

    suspend fun sincronizarPorViaje(viajeId: Long): Result<List<HistorialResponse>> {
        return runCatching {
            val remotos = historialApi.listarPorViaje(viajeId)
            val entidades = remotos.map {
                HistorialEstado(
                    id = it.id,
                    fechaHora = it.fechaHora,
                    detalle = it.detalle,
                    viajeId = it.viajeId,
                    estadoAnteriorId = it.estadoAnteriorId,
                    estadoNuevoId = it.estadoNuevoId,
                    cambiadoPorId = it.cambiadoPorId
                )
            }
            historialDao.insertarTodos(entidades)
            remotos
        }
    }

    suspend fun registrar(solicitud: HistorialEstado): Result<HistorialResponse> {
        return runCatching {
            val creado = historialApi.registrar(solicitud)
            historialDao.insertar(
                HistorialEstado(
                    id = creado.id,
                    fechaHora = creado.fechaHora,
                    detalle = creado.detalle,
                    viajeId = creado.viajeId,
                    estadoAnteriorId = creado.estadoAnteriorId,
                    estadoNuevoId = creado.estadoNuevoId,
                    cambiadoPorId = creado.cambiadoPorId
                )
            )
            creado
        }
    }
}
