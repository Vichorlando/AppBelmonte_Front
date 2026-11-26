package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.DireccionApiService
import com.example.movilbelmonte.dao.DireccionDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.model.Direccion
import com.example.movilbelmonte.model.DireccionDatos
import com.example.movilbelmonte.model.DireccionResponse
import kotlinx.coroutines.flow.Flow

class DireccionRepository(
    private val direccionDao: DireccionDao,
    private val direccionApi: DireccionApiService = RetrofitClient.direccionApi
) {

    val direcciones: Flow<List<Direccion>> = direccionDao.obtenerTodas()

    fun obtenerPorComuna(comunaId: Long): Flow<List<Direccion>> =
        direccionDao.obtenerPorComuna(comunaId)

    suspend fun obtenerPorId(id: Long): Direccion? {
        return try {
            val remota = direccionApi.obtener(id)
            val entidad = Direccion(
                id = remota.id,
                calle = remota.calle,
                latitud = remota.latitud,
                longitud = remota.longitud,
                comunaId = remota.comunaId
            )
            direccionDao.insertar(entidad)
            entidad
        } catch (e: Exception) {
            direccionDao.obtenerPorId(id)
        }
    }

    suspend fun crear(solicitud: DireccionDatos): Result<DireccionResponse> {
        return runCatching {
            val creada = direccionApi.crear(solicitud)
            direccionDao.insertar(
                Direccion(
                    id = creada.id,
                    calle = creada.calle,
                    latitud = creada.latitud,
                    longitud = creada.longitud,
                    comunaId = creada.comunaId
                )
            )
            creada
        }
    }
}
