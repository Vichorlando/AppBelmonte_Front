package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "viajes")
data class Viaje(
    @PrimaryKey
    val id: Long,
    val fechaAsignacion: LocalDateTime,
    val horaInicioReal: LocalDateTime? = null,
    val horaFinReal: LocalDateTime? = null,
    val solicitudId: Long,
    val conductorId: Long,
    val asignadoPorId: Long,
    val estadoId: Long
)
