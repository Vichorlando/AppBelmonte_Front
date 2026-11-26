package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "historial_estados")
data class HistorialEstado(
    @PrimaryKey
    val id: Long,
    val fechaHora: LocalDateTime,
    val detalle: String? = null,
    val viajeId: Long,
    val estadoAnteriorId: Long? = null,
    val estadoNuevoId: Long,
    val cambiadoPorId: Long
)
