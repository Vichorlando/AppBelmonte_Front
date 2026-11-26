package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.EstadoSolicitud
import kotlinx.coroutines.flow.Flow

@Dao
interface EstadoSolicitudDao {

    @Query("SELECT * FROM estados_solicitud ORDER BY id ASC")
    fun obtenerTodos(): Flow<List<EstadoSolicitud>>

    @Query("SELECT * FROM estados_solicitud WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): EstadoSolicitud?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(estados: List<EstadoSolicitud>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(estado: EstadoSolicitud)

    @Delete
    suspend fun eliminar(estado: EstadoSolicitud)

    @Query("DELETE FROM estados_solicitud")
    suspend fun eliminarTodos()
}
