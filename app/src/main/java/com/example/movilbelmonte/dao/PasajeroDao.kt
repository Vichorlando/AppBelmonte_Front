package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.Pasajero
import kotlinx.coroutines.flow.Flow

@Dao
interface PasajeroDao {

    @Query("SELECT * FROM pasajeros ORDER BY nombre ASC")
    fun obtenerTodos(): Flow<List<Pasajero>>

    @Query("SELECT * FROM pasajeros WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): Pasajero?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(pasajeros: List<Pasajero>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(pasajero: Pasajero)

    @Delete
    suspend fun eliminar(pasajero: Pasajero)

    @Query("DELETE FROM pasajeros")
    suspend fun eliminarTodos()
}
