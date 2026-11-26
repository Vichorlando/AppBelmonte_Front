package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.EstadoSolicitud
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface EstadoSolicitudApiService {

    @GET("api/estados-solicitud")
    suspend fun listar(): List<EstadoSolicitud>

    @GET("api/estados-solicitud/{id}")
    suspend fun obtener(@Path("id") id: Long): EstadoSolicitud

    @GET("api/estados-solicitud/nombre/{nombre}")
    suspend fun obtenerPorNombre(@Path("nombre") nombre: String): EstadoSolicitud

    @POST("api/estados-solicitud")
    suspend fun crear(@Body solicitud: EstadoSolicitud): EstadoSolicitud

    @PUT("api/estados-solicitud/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body solicitud: EstadoSolicitud
    ): EstadoSolicitud
}
