package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.HistorialEstado
import com.example.movilbelmonte.model.HistorialResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface HistorialEstadoApiService {

    @POST("api/historial")
    suspend fun registrar(@Body solicitud: HistorialEstado): HistorialResponse

    @GET("api/historial/viaje/{viajeId}")
    suspend fun listarPorViaje(@Path("viajeId") viajeId: Long): List<HistorialResponse>
}
