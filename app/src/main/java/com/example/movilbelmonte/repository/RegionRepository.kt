package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.RegionApiService
import com.example.movilbelmonte.dao.RegionDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.model.Region
import kotlinx.coroutines.flow.Flow

class RegionRepository(
    private val regionDao: RegionDao,
    private val regionApi: RegionApiService = RetrofitClient.regionApi
) {

    val regiones: Flow<List<Region>> = regionDao.obtenerTodas()

    suspend fun sincronizar(): Result<Unit> {
        return runCatching {
            val remotas = regionApi.listar()
            regionDao.insertarTodas(remotas)
        }
    }

    suspend fun obtenerPorId(id: Long): Region? {
        return try {
            val remota = regionApi.obtener(id)
            regionDao.insertar(remota)
            remota
        } catch (e: Exception) {
            regionDao.obtenerPorId(id)
        }
    }

    suspend fun crear(region: Region): Result<Region> {
        return runCatching {
            val creada = regionApi.crear(region)
            regionDao.insertar(creada)
            creada
        }
    }

    suspend fun actualizar(id: Long, region: Region): Result<Region> {
        return runCatching {
            val actualizada = regionApi.actualizar(id, region)
            regionDao.insertar(actualizada)
            actualizada
        }
    }
}
