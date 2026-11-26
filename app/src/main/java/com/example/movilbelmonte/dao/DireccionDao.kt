package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.Direccion
import kotlinx.coroutines.flow.Flow

@Dao
interface DireccionDao {

    @Query("SELECT * FROM direcciones ORDER BY calle ASC")
    fun obtenerTodas(): Flow<List<Direccion>>

    @Query("SELECT * FROM direcciones WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): Direccion?

    @Query("SELECT * FROM direcciones WHERE comunaId = :comunaId ORDER BY calle ASC")
    fun obtenerPorComuna(comunaId: Long): Flow<List<Direccion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(direcciones: List<Direccion>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(direccion: Direccion)

    @Delete
    suspend fun eliminar(direccion: Direccion)

    @Query("DELETE FROM direcciones")
    suspend fun eliminarTodas()
}
