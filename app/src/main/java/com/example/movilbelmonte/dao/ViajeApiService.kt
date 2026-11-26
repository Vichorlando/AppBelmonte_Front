package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.AsignacionRequest
import com.example.movilbelmonte.model.ReasignacionRequest
import com.example.movilbelmonte.model.ViajeResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ViajeApiService {

    @POST("api/viajes")
    suspend fun asignar(@Body solicitud: AsignacionRequest): ViajeResponse

    @PUT("api/viajes/{id}/reasignar")
    suspend fun reasignar(
        @Path("id") id: Long,
        @Body solicitud: ReasignacionRequest
    ): ViajeResponse

    @GET("api/viajes")
    suspend fun listar(@Query("fecha") fecha: String? = null): List<ViajeResponse>

    @GET("api/viajes/mis-viajes/{conductorId}")
    suspend fun listarMios(@Path("conductorId") conductorId: Long): List<ViajeResponse>

    @GET("api/viajes/mis-viajes/{conductorId}/hoy")
    suspend fun listarHoy(@Path("conductorId") conductorId: Long): List<ViajeResponse>

    @GET("api/viajes/{id}")
    suspend fun obtener(@Path("id") id: Long): ViajeResponse

    @PUT("api/viajes/{id}/iniciar")
    suspend fun iniciar(@Path("id") id: Long): ViajeResponse

    @PUT("api/viajes/{id}/finalizar")
    suspend fun finalizar(@Path("id") id: Long): ViajeResponse
}
