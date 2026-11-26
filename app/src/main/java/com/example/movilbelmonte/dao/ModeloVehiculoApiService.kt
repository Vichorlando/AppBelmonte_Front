package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.ModeloVehiculo
import com.example.movilbelmonte.model.ModeloVehiculoResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ModeloVehiculoApiService {

    @GET("api/modelos")
    suspend fun listar(@Query("marcaId") marcaId: Long? = null): List<ModeloVehiculoResponse>

    @GET("api/modelos/{id}")
    suspend fun obtener(@Path("id") id: Long): ModeloVehiculoResponse

    @POST("api/modelos")
    suspend fun crear(@Body solicitud: ModeloVehiculo): ModeloVehiculoResponse

    @PUT("api/modelos/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body solicitud: ModeloVehiculo
    ): ModeloVehiculoResponse
}
