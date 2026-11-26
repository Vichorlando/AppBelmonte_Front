package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "direcciones")
data class Direccion(
    @PrimaryKey
    val id: Long,
    val calle: String,
    val latitud: Double,
    val longitud: Double,
    val comunaId: Long
)
