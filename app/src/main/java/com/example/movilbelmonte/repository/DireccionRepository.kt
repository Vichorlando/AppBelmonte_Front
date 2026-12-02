package com.example.movilbelmonte.repository

import com.example.movilbelmonte.dao.DireccionApiService
import com.example.movilbelmonte.dao.DireccionDao
import com.example.movilbelmonte.dao.RetrofitClient
import com.example.movilbelmonte.model.Direccion
import com.example.movilbelmonte.model.DireccionDatos
import com.example.movilbelmonte.model.DireccionResponse
import com.example.movilbelmonte.model.LugarMapa
import java.util.Locale
import kotlinx.coroutines.flow.Flow

class DireccionRepository(
    private val direccionDao: DireccionDao,
    private val direccionApi: DireccionApiService = RetrofitClient.direccionApi
) {

    val direcciones: Flow<List<Direccion>> = direccionDao.obtenerTodas()

    fun obtenerPorComuna(comunaId: Long): Flow<List<Direccion>> =
        direccionDao.obtenerPorComuna(comunaId)

    suspend fun obtenerPorId(id: Long): Direccion? {
        return try {
            val remota = direccionApi.obtener(id)
            val entidad = Direccion(
                id = remota.id,
                calle = remota.calle,
                latitud = remota.latitud,
                longitud = remota.longitud,
                comunaId = remota.comunaId
            )
            direccionDao.insertar(entidad)
            entidad
        } catch (e: Exception) {
            direccionDao.obtenerPorId(id)
        }
    }

    suspend fun crear(solicitud: DireccionDatos): Result<DireccionResponse> {
        return runCatching {
            val creada = direccionApi.crear(solicitud)
            direccionDao.insertar(
                Direccion(
                    id = creada.id,
                    calle = creada.calle,
                    latitud = creada.latitud,
                    longitud = creada.longitud,
                    comunaId = creada.comunaId
                )
            )
            creada
        }
    }


    //API mapas
    suspend fun obtenerLugarPorCoordenadas(latitud: Double, longitud: Double): LugarMapa {
        val coordenadasTexto = String.format(Locale.US, "%.5f, %.5f", latitud, longitud)

        return try {
            val respuesta = direccionApi.obtenerLugarReverso(
                latitud = latitud,
                longitud = longitud
            )
            val dir = respuesta.address
            val calleBase = dir?.road
            val numero = dir?.houseNumber

            val calle = when {
                !calleBase.isNullOrBlank() && !numero.isNullOrBlank() -> "$calleBase $numero"
                !calleBase.isNullOrBlank() -> calleBase
                !respuesta.name.isNullOrBlank() -> respuesta.name
                !respuesta.displayName.isNullOrBlank() -> respuesta.displayName.substringBefore(",")
                else -> "Punto ($coordenadasTexto)"
            }

            val zonas = listOfNotNull(
                dir?.cityDistrict,
                dir?.municipality,
                dir?.suburb,
                dir?.town,
                dir?.city
            ).joinToString(" ")

            LugarMapa(
                calle = calle,
                comunaDetectada = zonas.ifBlank { null },
                latitud = latitud,
                longitud = longitud
            )
        } catch (e: Exception) {
            LugarMapa(
                calle = "Punto ($coordenadasTexto)",
                comunaDetectada = null,
                latitud = latitud,
                longitud = longitud
            )
        }
    }
}