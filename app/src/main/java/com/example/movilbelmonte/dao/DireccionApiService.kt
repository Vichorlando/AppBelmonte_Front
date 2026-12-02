package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.DireccionDatos
import com.example.movilbelmonte.model.DireccionResponse
import com.example.movilbelmonte.model.NominatimResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface DireccionApiService {

    @POST("api/direcciones")
    suspend fun crear(@Body solicitud: DireccionDatos): DireccionResponse

    @GET("api/direcciones/{id}")
    suspend fun obtener(@Path("id") id: Long): DireccionResponse

    @GET("https://nominatim.openstreetmap.org/reverse")
    suspend fun obtenerLugarReverso(
        @Query("lat") latitud: Double,
        @Query("lon") longitud: Double,
        @Query("format") formato: String = "jsonv2",
        @Query("accept-language") idioma: String = "es",
        @Header("User-Agent") userAgent: String = "MovilBelmonteApp/1.0"
    ): NominatimResponse
}