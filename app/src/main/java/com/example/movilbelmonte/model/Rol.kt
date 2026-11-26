package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName= "roles")
data class Rol(
    @PrimaryKey
    val id: Long,
    val nombre: String
)
