package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.Viaje
import kotlinx.coroutines.flow.Flow

@Dao
interface ViajeDao {

    @Query("SELECT * FROM viajes ORDER BY fechaAsignacion DESC")
    fun obtenerTodos(): Flow<List<Viaje>>

    @Query("SELECT * FROM viajes WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): Viaje?

    @Query("SELECT * FROM viajes WHERE conductorId = :conductorId ORDER BY fechaAsignacion DESC")
    fun obtenerPorConductor(conductorId: Long): Flow<List<Viaje>>

    @Query("SELECT * FROM viajes WHERE estadoId = :estadoId ORDER BY fechaAsignacion DESC")
    fun obtenerPorEstado(estadoId: Long): Flow<List<Viaje>>

    @Query("SELECT * FROM viajes WHERE solicitudId = :solicitudId LIMIT 1")
    suspend fun obtenerPorSolicitud(solicitudId: Long): Viaje?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(viajes: List<Viaje>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(viaje: Viaje)

    @Delete
    suspend fun eliminar(viaje: Viaje)

    @Query("DELETE FROM viajes")
    suspend fun eliminarTodos()
}
