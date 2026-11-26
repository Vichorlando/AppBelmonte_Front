package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conductores")
data class Conductor(
    @PrimaryKey
    val id: Long,
    val numeroLicencia: String,
    val disponible: Boolean = true,
    val vehiculoId: Long
)
