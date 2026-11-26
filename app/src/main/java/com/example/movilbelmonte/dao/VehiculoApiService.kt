package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.Vehiculo
import com.example.movilbelmonte.model.VehiculoResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface VehiculoApiService {

    @GET("api/vehiculos")
    suspend fun listar(): List<VehiculoResponse>

    @GET("api/vehiculos/{id}")
    suspend fun obtener(@Path("id") id: Long): VehiculoResponse

    @POST("api/vehiculos")
    suspend fun crear(@Body solicitud: Vehiculo): VehiculoResponse

    @PUT("api/vehiculos/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body solicitud: Vehiculo
    ): VehiculoResponse
}
