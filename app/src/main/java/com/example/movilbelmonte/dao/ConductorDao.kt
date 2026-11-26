package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.Conductor
import kotlinx.coroutines.flow.Flow

@Dao
interface ConductorDao {

    @Query("SELECT * FROM conductores ORDER BY id ASC")
    fun obtenerTodos(): Flow<List<Conductor>>

    @Query("SELECT * FROM conductores WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): Conductor?

    @Query("SELECT * FROM conductores WHERE disponible = 1 ORDER BY id ASC")
    fun obtenerDisponibles(): Flow<List<Conductor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(conductores: List<Conductor>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(conductor: Conductor)

    @Delete
    suspend fun eliminar(conductor: Conductor)

    @Query("DELETE FROM conductores")
    suspend fun eliminarTodos()
}
