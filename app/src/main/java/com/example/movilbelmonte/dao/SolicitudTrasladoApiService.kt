package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.SolicitudRequest
import com.example.movilbelmonte.model.SolicitudResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SolicitudTrasladoApiService {

    @POST("api/solicitudes")
    suspend fun crear(@Body solicitud: SolicitudRequest): SolicitudResponse

    @GET("api/solicitudes/mias/{solicitanteId}")
    suspend fun listarMias(@Path("solicitanteId") solicitanteId: Long): List<SolicitudResponse>

    @PUT("api/solicitudes/{id}/cancelar")
    suspend fun cancelar(@Path("id") id: Long): SolicitudResponse

    @GET("api/solicitudes")
    suspend fun listarPorIds(
        @Query("ids") ids: List<Long>,
        @Query("fecha") fecha: String? = null
    ): List<SolicitudResponse>

    @GET("api/solicitudes")
    suspend fun listar(
        @Query("estado") estado: Long? = null,
        @Query("fecha") fecha: String? = null
    ): List<SolicitudResponse>

    @GET("api/solicitudes/{id}")
    suspend fun obtener(@Path("id") id: Long): SolicitudResponse

    @PUT("api/solicitudes/{id}/asignar")
    suspend fun asignar(@Path("id") id: Long): SolicitudResponse
}
