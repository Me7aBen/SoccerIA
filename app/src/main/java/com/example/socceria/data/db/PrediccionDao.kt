package com.example.socceria.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PrediccionDao {

    @Query("SELECT * FROM predicciones WHERE partidoId = :partidoId")
    fun getByPartidoId(partidoId: Int): Flow<PrediccionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(prediccion: PrediccionEntity)
}
