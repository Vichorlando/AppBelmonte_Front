package com.example.movilbelmonte.dao

import com.example.movilbelmonte.model.Pasajero
import com.example.movilbelmonte.model.PasajeroDatos
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface PasajeroApiService {

    @POST("api/pasajeros")
    suspend fun crear(@Body solicitud: PasajeroDatos): Pasajero

    @GET("api/pasajeros/{id}")
    suspend fun obtener(@Path("id") id: Long): Pasajero
}
