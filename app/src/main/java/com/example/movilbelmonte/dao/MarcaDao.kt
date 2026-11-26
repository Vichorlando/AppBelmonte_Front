package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.Marca
import kotlinx.coroutines.flow.Flow

@Dao
interface MarcaDao {

    @Query("SELECT * FROM marcas ORDER BY nombre ASC")
    fun obtenerTodas(): Flow<List<Marca>>

    @Query("SELECT * FROM marcas WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): Marca?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(marcas: List<Marca>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(marca: Marca)

    @Delete
    suspend fun eliminar(marca: Marca)

    @Query("DELETE FROM marcas")
    suspend fun eliminarTodas()
}