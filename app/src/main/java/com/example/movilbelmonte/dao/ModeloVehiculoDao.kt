package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.ModeloVehiculo
import kotlinx.coroutines.flow.Flow

@Dao
interface ModeloVehiculoDao {

    @Query("SELECT * FROM modelos_vehiculo ORDER BY nombre ASC")
    fun obtenerTodos(): Flow<List<ModeloVehiculo>>

    @Query("SELECT * FROM modelos_vehiculo WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): ModeloVehiculo?

    @Query("SELECT * FROM modelos_vehiculo WHERE marcaId = :marcaId ORDER BY nombre ASC")
    fun obtenerPorMarca(marcaId: Long): Flow<List<ModeloVehiculo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(modelos: List<ModeloVehiculo>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(modelo: ModeloVehiculo)

    @Delete
    suspend fun eliminar(modelo: ModeloVehiculo)

    @Query("DELETE FROM modelos_vehiculo")
    suspend fun eliminarTodos()
}
