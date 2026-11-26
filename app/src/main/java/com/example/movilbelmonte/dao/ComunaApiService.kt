package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.Comuna
import com.example.movilbelmonte.model.ComunaResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ComunaApiService {

    @GET("api/comunas")
    suspend fun listar(@Query("regionId") regionId: Long? = null): List<ComunaResponse>

    @GET("api/comunas/{id}")
    suspend fun obtener(@Path("id") id: Long): ComunaResponse

    @POST("api/comunas")
    suspend fun crear(@Body solicitud: Comuna): ComunaResponse

    @PUT("api/comunas/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body solicitud: Comuna
    ): ComunaResponse
}
