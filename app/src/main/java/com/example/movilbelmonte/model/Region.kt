package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "regiones")
data class Region(
    @PrimaryKey
    val id: Long,
    val nombre: String
)
