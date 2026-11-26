package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "marcas")
data class Marca(
    @PrimaryKey
    val id: Long,
    val nombre: String
)
