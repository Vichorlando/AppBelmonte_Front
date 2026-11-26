package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.dao.RolApiService
import com.example.movilbelmonte.dao.RolDao
import com.example.movilbelmonte.model.Rol
import kotlinx.coroutines.flow.Flow

class RolRepository(
    private val rolDao: RolDao,
    private val rolApi: RolApiService = RetrofitClient.rolApi
) {


    val roles: Flow<List<Rol>> = rolDao.obtenerTodos()

    // Sincronización desde el Microservicio
    suspend fun sincronizar(): Result<Unit> {
        return runCatching {
            val remotos = rolApi.listar() //Capturamos los roles desde el MS
            rolDao.insertarTodos(remotos)
        }
    }

    suspend fun obtenerPorId(id: Long): Rol? {
        return try {
            val remoto = rolApi.obtener(id) //Intenta capturar los roles por conexión a la API roles
            rolDao.insertar(remoto)
            remoto
        } catch (e: Exception) { //Si falla lo anterior, consulta la base de datos local
            rolDao.obtenerPorId(id)
        }
    }

    suspend fun obtenerPorNombre(nombre: String): Rol? {
        return runCatching {
            val remoto = rolApi.obtenerPorNombre(nombre)
            rolDao.insertar(remoto)
            remoto
        }.getOrNull()
    }

    // 4. Escritura en el Microservicio y actualización inmediata de la caché local
    suspend fun crear(rol: Rol): Result<Rol> {
        return runCatching {
            val creado = rolApi.crear(rol)
            rolDao.insertar(creado)
            creado
        }
    }

    suspend fun actualizar(id: Long, rol: Rol): Result<Rol> {
        return runCatching {
            val actualizado = rolApi.actualizar(id, rol)
            rolDao.insertar(actualizado)
            actualizado
        }
    }
}