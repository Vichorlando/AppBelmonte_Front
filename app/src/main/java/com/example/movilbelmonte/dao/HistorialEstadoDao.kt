package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.HistorialEstado
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialEstadoDao {

    @Query("SELECT * FROM historial_estados ORDER BY fechaHora DESC")
    fun obtenerTodos(): Flow<List<HistorialEstado>>

    @Query("SELECT * FROM historial_estados WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): HistorialEstado?

    @Query("SELECT * FROM historial_estados WHERE viajeId = :viajeId ORDER BY fechaHora ASC")
    fun obtenerPorViaje(viajeId: Long): Flow<List<HistorialEstado>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(historiales: List<HistorialEstado>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(historial: HistorialEstado)

    @Delete
    suspend fun eliminar(historial: HistorialEstado)

    @Query("DELETE FROM historial_estados")
    suspend fun eliminarTodos()
}
