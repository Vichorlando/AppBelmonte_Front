package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.EstadoViaje
import kotlinx.coroutines.flow.Flow

@Dao
interface EstadoViajeDao {

    @Query("SELECT * FROM estados_viaje ORDER BY id ASC")
    fun obtenerTodos(): Flow<List<EstadoViaje>>

    @Query("SELECT * FROM estados_viaje WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): EstadoViaje?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(estados: List<EstadoViaje>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(estado: EstadoViaje)

    @Delete
    suspend fun eliminar(estado: EstadoViaje)

    @Query("DELETE FROM estados_viaje")
    suspend fun eliminarTodos()
}
