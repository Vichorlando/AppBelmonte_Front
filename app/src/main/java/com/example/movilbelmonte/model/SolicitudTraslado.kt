package com.example.movilbelmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Entity(tableName = "solicitudes_traslado")
data class SolicitudTraslado(
    @PrimaryKey
    val id: Long,
    val fecha: LocalDate,
    val hora: LocalTime,
    val numeroVuelo: String? = null,
    val observaciones: String? = null,
    val fechaCreacion: LocalDateTime,
    val solicitanteId: Long,
    val pasajeroId: Long,
    val origenId: Long,
    val destinoId: Long,
    val estadoId: Long
)
