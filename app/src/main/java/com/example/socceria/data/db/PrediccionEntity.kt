package com.example.socceria.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "predicciones")
data class PrediccionEntity(
    @PrimaryKey val partidoId: Int,
    val texto: String,
    val generadaEn: Long
)
