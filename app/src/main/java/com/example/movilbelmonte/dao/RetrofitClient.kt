package com.example.movilbelmonte.dao

import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializer
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

object RetrofitClient {

    // http://127.0.0.1:8080/ puerto directo del emulador a la IP del Computador
    private const val BASE_URL = "http://127.0.0.1:8080/"

    private val gson = GsonBuilder()
        .registerTypeAdapter(
            LocalDate::class.java,
            JsonSerializer<LocalDate> { src, _, _ -> JsonPrimitive(src.toString()) }
        )
        .registerTypeAdapter(
            LocalDate::class.java,
            JsonDeserializer { json, _, _ -> LocalDate.parse(json.asString) }
        )
        .registerTypeAdapter(
            LocalTime::class.java,
            JsonSerializer<LocalTime> { src, _, _ -> JsonPrimitive(src.toString()) }
        )
        .registerTypeAdapter(
            LocalTime::class.java,
            JsonDeserializer { json, _, _ -> LocalTime.parse(json.asString) }
        )
        .registerTypeAdapter(
            LocalDateTime::class.java,
            JsonSerializer<LocalDateTime> { src, _, _ -> JsonPrimitive(src.toString()) }
        )
        .registerTypeAdapter(
            LocalDateTime::class.java,
            JsonDeserializer { json, _, _ -> LocalDateTime.parse(json.asString) }
        )
        .create()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    // Nivel 0
    val rolApi: RolApiService by lazy { retrofit.create(RolApiService::class.java) }
    val marcaApi: MarcaApiService by lazy { retrofit.create(MarcaApiService::class.java) }
    val regionApi: RegionApiService by lazy { retrofit.create(RegionApiService::class.java) }
    val pasajeroApi: PasajeroApiService by lazy { retrofit.create(PasajeroApiService::class.java) }
    val estadoSolicitudApi: EstadoSolicitudApiService by lazy {
        retrofit.create(EstadoSolicitudApiService::class.java)
    }
    val estadoViajeApi: EstadoViajeApiService by lazy {
        retrofit.create(EstadoViajeApiService::class.java)
    }

    // Nivel 1
    val usuarioApi: UsuarioApiService by lazy { retrofit.create(UsuarioApiService::class.java) }
    val modeloVehiculoApi: ModeloVehiculoApiService by lazy {
        retrofit.create(ModeloVehiculoApiService::class.java)
    }
    val comunaApi: ComunaApiService by lazy { retrofit.create(ComunaApiService::class.java) }
    val vehiculoApi: VehiculoApiService by lazy { retrofit.create(VehiculoApiService::class.java) }
    val direccionApi: DireccionApiService by lazy {
        retrofit.create(DireccionApiService::class.java)
    }

    // Nivel 2, 3 y 4
    val conductorApi: ConductorApiService by lazy {
        retrofit.create(ConductorApiService::class.java)
    }
    val historialEstadoApi: HistorialEstadoApiService by lazy {
        retrofit.create(HistorialEstadoApiService::class.java)
    }
    val solicitudTrasladoApi: SolicitudTrasladoApiService by lazy {
        retrofit.create(SolicitudTrasladoApiService::class.java)
    }
    val viajeApi: ViajeApiService by lazy { retrofit.create(ViajeApiService::class.java) }
}