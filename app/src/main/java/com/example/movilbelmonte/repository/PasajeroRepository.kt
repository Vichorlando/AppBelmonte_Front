package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.PasajeroApiService
import com.example.movilbelmonte.dao.PasajeroDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.model.Pasajero
import com.example.movilbelmonte.model.PasajeroDatos
import kotlinx.coroutines.flow.Flow

class PasajeroRepository(
    private val pasajeroDao: PasajeroDao,
    private val pasajeroApi: PasajeroApiService = RetrofitClient.pasajeroApi
) {

    val pasajeros: Flow<List<Pasajero>> = pasajeroDao.obtenerTodos()

    suspend fun obtenerPorId(id: Long): Pasajero? {
        return try {
            val remoto = pasajeroApi.obtener(id)
            pasajeroDao.insertar(remoto)
            remoto
        } catch (e: Exception) {
            pasajeroDao.obtenerPorId(id)
        }
    }

    suspend fun crear(solicitud: PasajeroDatos): Result<Pasajero> {
        return runCatching {
            val creado = pasajeroApi.crear(solicitud)
            pasajeroDao.insertar(creado)
            creado
        }
    }
}
