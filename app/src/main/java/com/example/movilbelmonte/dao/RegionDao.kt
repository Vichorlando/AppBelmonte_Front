package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.Region
import kotlinx.coroutines.flow.Flow

@Dao
interface RegionDao {

    @Query("SELECT * FROM regiones ORDER BY id ASC")
    fun obtenerTodas(): Flow<List<Region>>

    @Query("SELECT * FROM regiones WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): Region?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(regiones: List<Region>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(region: Region)

    @Delete
    suspend fun eliminar(region: Region)

    @Query("DELETE FROM regiones")
    suspend fun eliminarTodas()
}
