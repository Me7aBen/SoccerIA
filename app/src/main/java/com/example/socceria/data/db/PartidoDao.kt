package com.example.socceria.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PartidoDao {

    @Query("SELECT * FROM partidos ORDER BY fechaHora ASC")
    fun getAll(): Flow<List<PartidoEntity>>

    @Query("SELECT * FROM partidos WHERE id = :id")
    fun getById(id: Int): Flow<PartidoEntity?>

    @Query("SELECT * FROM partidos WHERE fechaHora BETWEEN :inicio AND :fin ORDER BY fechaHora ASC")
    fun getPartidosEnRango(inicio: Long, fin: Long): Flow<List<PartidoEntity>>

    @Query("UPDATE partidos SET golesA = :golesA, golesB = :golesB, estado = :estado WHERE id = :id")
    suspend fun updateResultado(id: Int, golesA: Int, golesB: Int, estado: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(vararg partidos: PartidoEntity)
}
