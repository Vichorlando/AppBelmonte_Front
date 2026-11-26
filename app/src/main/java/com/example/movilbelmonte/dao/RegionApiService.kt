package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.Region
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RegionApiService {

    @GET("api/regiones")
    suspend fun listar(): List<Region>

    @GET("api/regiones/{id}")
    suspend fun obtener(@Path("id") id: Long): Region

    @POST("api/regiones")
    suspend fun crear(@Body solicitud: Region): Region

    @PUT("api/regiones/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body solicitud: Region
    ): Region
}
