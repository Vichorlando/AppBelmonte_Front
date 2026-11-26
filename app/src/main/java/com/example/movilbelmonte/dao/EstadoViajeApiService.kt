package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.EstadoViaje
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface EstadoViajeApiService {

    @GET("api/estados-viaje")
    suspend fun listar(): List<EstadoViaje>

    @GET("api/estados-viaje/{id}")
    suspend fun obtener(@Path("id") id: Long): EstadoViaje

    @GET("api/estados-viaje/nombre/{nombre}")
    suspend fun obtenerPorNombre(@Path("nombre") nombre: String): EstadoViaje

    @POST("api/estados-viaje")
    suspend fun crear(@Body solicitud: EstadoViaje): EstadoViaje

    @PUT("api/estados-viaje/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body solicitud: EstadoViaje
    ): EstadoViaje
}
