package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pasajeros")
data class Pasajero(
    @PrimaryKey
    val id: Long,
    val nombre: String,
    val telefono: String? = null
)
