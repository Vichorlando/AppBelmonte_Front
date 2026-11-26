package com.example.movilbelmonte.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movilbelmonte.model.Rol
import kotlinx.coroutines.flow.Flow

@Dao
interface RolDao {

    @Query("SELECT * FROM roles ORDER BY id ASC")
    fun obtenerTodos(): Flow<List<Rol>>

    @Query("SELECT * FROM roles WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): Rol?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(roles: List<Rol>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(rol: Rol)

    @Delete
    suspend fun eliminar(rol: Rol)

    @Query("DELETE FROM roles")
    suspend fun eliminarTodos()
}