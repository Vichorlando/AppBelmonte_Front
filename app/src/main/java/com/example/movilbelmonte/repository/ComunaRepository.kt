package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.ComunaApiService
import com.example.movilbelmonte.dao.ComunaDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.model.Comuna
import com.example.movilbelmonte.model.ComunaResponse
import kotlinx.coroutines.flow.Flow

class ComunaRepository(
    private val comunaDao: ComunaDao,
    private val comunaApi: ComunaApiService = RetrofitClient.comunaApi
) {

    val comunas: Flow<List<Comuna>> = comunaDao.obtenerTodas()

    fun obtenerPorRegion(regionId: Long): Flow<List<Comuna>> =
        comunaDao.obtenerPorRegion(regionId)

    suspend fun sincronizar(regionId: Long? = null): Result<List<ComunaResponse>> {
        return runCatching {
            val remotas = comunaApi.listar(regionId)
            val entidades = remotas.map {
                Comuna(id = it.id, nombre = it.nombre, regionId = it.regionId)
            }
            comunaDao.insertarTodas(entidades)
            remotas
        }
    }

    suspend fun obtenerPorId(id: Long): Comuna? {
        return try {
            val remota = comunaApi.obtener(id)
            val entidad = Comuna(id = remota.id, nombre = remota.nombre, regionId = remota.regionId)
            comunaDao.insertar(entidad)
            entidad
        } catch (e: Exception) {
            comunaDao.obtenerPorId(id)
        }
    }

    suspend fun crear(comuna: Comuna): Result<ComunaResponse> {
        return runCatching {
            val creada = comunaApi.crear(comuna)
            comunaDao.insertar(
                Comuna(id = creada.id, nombre = creada.nombre, regionId = creada.regionId)
            )
            creada
        }
    }

    suspend fun actualizar(id: Long, comuna: Comuna): Result<ComunaResponse> {
        return runCatching {
            val actualizada = comunaApi.actualizar(id, comuna)
            comunaDao.insertar(
                Comuna(id = actualizada.id, nombre = actualizada.nombre, regionId = actualizada.regionId)
            )
            actualizada
        }
    }
}
