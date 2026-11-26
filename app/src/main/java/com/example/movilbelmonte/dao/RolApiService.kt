package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.Rol
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RolApiService {

    @GET("api/roles")
    suspend fun listar(): List<Rol>

    @GET("api/roles/{id}")
    suspend fun obtener(@Path("id") id: Long): Rol

    @GET("api/roles/nombre/{nombre}")
    suspend fun obtenerPorNombre(@Path("nombre") nombre: String): Rol

    @POST("api/roles")
    suspend fun crear(@Body solicitud: Rol): Rol

    @PUT("api/roles/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body solicitud: Rol
    ): Rol
}
