package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.dao.UsuarioApiService
import com.example.movilbelmonte.dao.UsuarioDao
import com.example.movilbelmonte.model.LoginRequest
import com.example.movilbelmonte.model.LoginResponse
import com.example.movilbelmonte.model.RegistroRequest
import com.example.movilbelmonte.model.Usuario
import kotlinx.coroutines.flow.Flow

class UsuarioRepository(
    private val usuarioDao: UsuarioDao,
    private val usuarioApi: UsuarioApiService = RetrofitClient.usuarioApi
) {

    val usuarios: Flow<List<Usuario>> = usuarioDao.obtenerTodos()

    fun obtenerPorRol(rolId: Long): Flow<List<Usuario>> =
        usuarioDao.obtenerPorRol(rolId)

    // 1. Login contra AuthController (/api/auth/login) y guardado de sesión en Room
    suspend fun login(correo: String, contrasena: String): Result<LoginResponse> {
        return runCatching {
            val respuesta = usuarioApi.login(LoginRequest(correo = correo, contrasena = contrasena))

            // Tras un login exitoso, consultamos el perfil completo (/api/usuarios/{id})
            // y lo guardamos en Room sin contraseña para acceso rápido offline
            runCatching {
                val perfil = usuarioApi.obtener(respuesta.id)
                usuarioDao.insertar(
                    Usuario(
                        id = perfil.id,
                        nombre = perfil.nombre,
                        correo = perfil.correo,
                        telefono = perfil.telefono,
                        activo = perfil.activo,
                        rolId = perfil.rolId
                    )
                )
            }
            respuesta
        }
    }

    // 2. Registro contra AuthController (/api/auth/registro -> devuelve 201 Created sin body)
    suspend fun registrar(solicitud: RegistroRequest): Result<Unit> {
        return runCatching {
            val response = usuarioApi.registrar(solicitud)
            if (!response.isSuccessful) {
                throw IllegalStateException("Error al registrar usuario: HTTP ${response.code()}")
            }
        }
    }

    // 3. Consulta de perfil con fallback a caché local Room
    suspend fun obtenerPorId(id: Long): Usuario? {
        return try {
            val remoto = usuarioApi.obtener(id)
            val entidad = Usuario(
                id = remoto.id,
                nombre = remoto.nombre,
                correo = remoto.correo,
                telefono = remoto.telefono,
                activo = remoto.activo,
                rolId = remoto.rolId
            )
            usuarioDao.insertar(entidad)
            entidad
        } catch (e: Exception) {
            usuarioDao.obtenerPorId(id)
        }
    }

    suspend fun listarConductoresRegistrados(): List<Usuario> {
        var fallosSeguidos = 0
        var idActual = 1L

        while (idActual <= 100L && fallosSeguidos < 5) {
            try {
                val remoto = usuarioApi.obtener(idActual)
                usuarioDao.insertar(
                    Usuario(
                        id = remoto.id,
                        nombre = remoto.nombre,
                        correo = remoto.correo,
                        telefono = remoto.telefono,
                        activo = remoto.activo,
                        rolId = remoto.rolId
                    )
                )
                fallosSeguidos = 0
            } catch (e: Exception) {
                fallosSeguidos++
            }
            idActual++
        }

        val encontrados = mutableListOf<Usuario>()
        for (id in 1L until idActual) {
            val local = usuarioDao.obtenerPorId(id)
            if (local != null && local.rolId == 3L && local.activo) {
                encontrados.add(local)
            }
        }
        return encontrados
    }
}
