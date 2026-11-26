package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.DireccionDatos
import com.example.movilbelmonte.model.DireccionResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface DireccionApiService {

    @POST("api/direcciones")
    suspend fun crear(@Body solicitud: DireccionDatos): DireccionResponse

    @GET("api/direcciones/{id}")
    suspend fun obtener(@Path("id") id: Long): DireccionResponse
}
