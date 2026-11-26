package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.MarcaApiService
import com.example.movilbelmonte.dao.MarcaDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.model.Marca
import kotlinx.coroutines.flow.Flow

class MarcaRepository(
    private val marcaDao: MarcaDao,
    private val marcaApi: MarcaApiService = RetrofitClient.marcaApi
) {


    val marcas: Flow<List<Marca>> = marcaDao.obtenerTodas()


    suspend fun sincronizar(): Result<Unit> {
        return runCatching {
            val remotas = marcaApi.listar()
            marcaDao.insertarTodas(remotas)
        }
    }

    suspend fun obtenerPorId(id: Long): Marca? {
        return try {
            val remota = marcaApi.obtener(id)
            marcaDao.insertar(remota)
            remota
        } catch (e: Exception) {
            marcaDao.obtenerPorId(id)
        }
    }

    suspend fun crear(marca: Marca): Result<Marca> {
        return runCatching {
            val creada = marcaApi.crear(marca)
            marcaDao.insertar(creada)
            creada
        }
    }

    suspend fun actualizar(id: Long, marca: Marca): Result<Marca> {
        return runCatching {
            val actualizada = marcaApi.actualizar(id, marca)
            marcaDao.insertar(actualizada)
            actualizada
        }
    }
}