package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.Vehiculo
import kotlinx.coroutines.flow.Flow

@Dao
interface VehiculoDao {

    @Query("SELECT * FROM vehiculos ORDER BY patente ASC")
    fun obtenerTodos(): Flow<List<Vehiculo>>

    @Query("SELECT * FROM vehiculos WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): Vehiculo?

    @Query("SELECT * FROM vehiculos WHERE modeloId = :modeloId ORDER BY patente ASC")
    fun obtenerPorModelo(modeloId: Long): Flow<List<Vehiculo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(vehiculos: List<Vehiculo>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(vehiculo: Vehiculo)

    @Delete
    suspend fun eliminar(vehiculo: Vehiculo)

    @Query("DELETE FROM vehiculos")
    suspend fun eliminarTodos()
}
