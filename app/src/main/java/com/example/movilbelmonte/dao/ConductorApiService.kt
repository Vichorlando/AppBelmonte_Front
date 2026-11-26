package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.ConductorRequest
import com.example.movilbelmonte.model.ConductorResponse
import com.example.movilbelmonte.model.DisponibilidadRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ConductorApiService {

    @POST("api/conductores/{usuarioId}")
    suspend fun crear(
        @Path("usuarioId") usuarioId: Long,
        @Body solicitud: ConductorRequest
    ): ConductorResponse

    @GET("api/conductores/disponibles")
    suspend fun listarDisponibles(): List<ConductorResponse>

    @GET("api/conductores/{id}")
    suspend fun obtener(@Path("id") id: Long): ConductorResponse

    @PUT("api/conductores/{id}/disponibilidad")
    suspend fun cambiarDisponibilidad(
        @Path("id") id: Long,
        @Body solicitud: DisponibilidadRequest
    ): ConductorResponse
}
