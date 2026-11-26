package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "estados_solicitud")
data class EstadoSolicitud(
    @PrimaryKey
    val id: Long,
    val nombre: String
)
