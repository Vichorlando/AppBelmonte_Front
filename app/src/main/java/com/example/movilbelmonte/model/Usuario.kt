package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey
    val id: Long,
    val nombre: String,
    val correo: String,
    val telefono: String? = null,
    val activo: Boolean = true,
    val rolId: Long
)
