package com.example.socceria.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "partidos")
data class PartidoEntity(
    @PrimaryKey val id: Int,
    val equipoA: String,
    val equipoB: String,
    val fechaHora: Long,
    val estadio: String,
    val fase: String,
    val golesA: Int? = null,
    val golesB: Int? = null,
    val estado: String = "PENDIENTE"
)
