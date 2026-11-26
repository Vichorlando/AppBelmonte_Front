package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "estados_viaje")
data class EstadoViaje(
    @PrimaryKey
    val id: Long,
    val nombre: String
)
