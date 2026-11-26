package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.Marca
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MarcaApiService {

    @GET("api/marcas")
    suspend fun listar(): List<Marca>

    @GET("api/marcas/{id}")
    suspend fun obtener(@Path("id") id: Long): Marca

    @POST("api/marcas")
    suspend fun crear(@Body solicitud: Marca): Marca

    @PUT("api/marcas/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body solicitud: Marca
    ): Marca
}
