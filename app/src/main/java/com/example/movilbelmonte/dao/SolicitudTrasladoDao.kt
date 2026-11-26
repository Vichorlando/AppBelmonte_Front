package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.SolicitudTraslado
import kotlinx.coroutines.flow.Flow

@Dao
interface SolicitudTrasladoDao {

    @Query("SELECT * FROM solicitudes_traslado ORDER BY fecha DESC, hora DESC")
    fun obtenerTodas(): Flow<List<SolicitudTraslado>>

    @Query("SELECT * FROM solicitudes_traslado WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): SolicitudTraslado?

    @Query("SELECT * FROM solicitudes_traslado WHERE solicitanteId = :solicitanteId ORDER BY fecha DESC, hora DESC")
    fun obtenerPorSolicitante(solicitanteId: Long): Flow<List<SolicitudTraslado>>

    @Query("SELECT * FROM solicitudes_traslado WHERE pasajeroId = :pasajeroId ORDER BY fecha DESC, hora DESC")
    fun obtenerPorPasajero(pasajeroId: Long): Flow<List<SolicitudTraslado>>

    @Query("SELECT * FROM solicitudes_traslado WHERE estadoId = :estadoId ORDER BY fecha ASC, hora ASC")
    fun obtenerPorEstado(estadoId: Long): Flow<List<SolicitudTraslado>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(solicitudes: List<SolicitudTraslado>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(solicitud: SolicitudTraslado)

    @Delete
    suspend fun eliminar(solicitud: SolicitudTraslado)

    @Query("DELETE FROM solicitudes_traslado")
    suspend fun eliminarTodas()
}
