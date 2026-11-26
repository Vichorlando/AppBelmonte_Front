package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "modelos_vehiculo")
data class ModeloVehiculo(
    @PrimaryKey
    val id: Long,
    val nombre: String,
    val marcaId: Long
)
