package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.Comuna
import kotlinx.coroutines.flow.Flow

@Dao
interface ComunaDao {

    @Query("SELECT * FROM comunas ORDER BY nombre ASC")
    fun obtenerTodas(): Flow<List<Comuna>>

    @Query("SELECT * FROM comunas WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): Comuna?

    @Query("SELECT * FROM comunas WHERE regionId = :regionId ORDER BY nombre ASC")
    fun obtenerPorRegion(regionId: Long): Flow<List<Comuna>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(comunas: List<Comuna>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(comuna: Comuna)

    @Delete
    suspend fun eliminar(comuna: Comuna)

    @Query("DELETE FROM comunas")
    suspend fun eliminarTodas()
}
