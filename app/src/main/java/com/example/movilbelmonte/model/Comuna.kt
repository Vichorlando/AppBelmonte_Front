package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comunas")
data class Comuna(
    @PrimaryKey
    val id: Long,
    val nombre: String,
    val regionId: Long
)
