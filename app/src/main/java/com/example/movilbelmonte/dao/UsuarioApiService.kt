package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.LoginRequest
import com.example.movilbelmonte.model.LoginResponse
import com.example.movilbelmonte.model.RegistroRequest
import com.example.movilbelmonte.model.UsuarioResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface UsuarioApiService {

    // Endpoints de AuthController (/api/auth)
    @POST("api/auth/registro")
    suspend fun registrar(@Body solicitud: RegistroRequest): Response<Unit>

    @POST("api/auth/login")
    suspend fun login(@Body solicitud: LoginRequest): LoginResponse

    // Endpoint de UsuarioController (/api/usuarios)
    @GET("api/usuarios/{id}")
    suspend fun obtener(@Path("id") id: Long): UsuarioResponse
}
