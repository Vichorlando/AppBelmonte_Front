package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehiculos")
data class Vehiculo(
    @PrimaryKey
    val id: Long,
    val patente: String,
    val anio: Int? = null,
    val modeloId: Long
)
