package com.example.socceria

import android.app.Application
import com.example.socceria.data.db.AppDatabase
import com.example.socceria.data.db.PartidoEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SoccerIAApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            seedFixtureIfEmpty()
        }
    }

    private suspend fun seedFixtureIfEmpty() {
        val db = AppDatabase.getInstance(this)
        val existing = db.partidoDao().getAll().first()
        if (existing.isNotEmpty()) return
        db.partidoDao().insertAll(*fixture2026())
    }
}

// epoch millis helpers: jun/jul 2026 UTC-5 (hora local EEUU)
private fun ts(year: Int, month: Int, day: Int, hour: Int, min: Int = 0): Long {
    val base = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("America/New_York")).apply {
        set(year, month - 1, day, hour, min, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }
    return base.timeInMillis
}

private fun fixture2026() = arrayOf(
    // ── Fase de Grupos ───────────────────────────────────────────────────
    PartidoEntity(
        id = 1,
        equipoA = "Argentina",
        equipoB = "Canadá",
        fechaHora = ts(2026, 6, 11, 18),
        estadio = "MetLife Stadium",
        fase = "Fase de Grupos"
    ),
    PartidoEntity(
        id = 2,
        equipoA = "Francia",
        equipoB = "México",
        fechaHora = ts(2026, 6, 12, 15),
        estadio = "AT&T Stadium",
        fase = "Fase de Grupos"
    ),
    PartidoEntity(
        id = 3,
        equipoA = "Brasil",
        equipoB = "Alemania",
        fechaHora = ts(2026, 6, 13, 18),
        estadio = "SoFi Stadium",
        fase = "Fase de Grupos"
    ),
    PartidoEntity(
        id = 4,
        equipoA = "España",
        equipoB = "Portugal",
        fechaHora = ts(2026, 6, 14, 15),
        estadio = "Levi's Stadium",
        fase = "Fase de Grupos"
    ),
    PartidoEntity(
        id = 5,
        equipoA = "Inglaterra",
        equipoB = "Marruecos",
        fechaHora = ts(2026, 6, 15, 18),
        estadio = "MetLife Stadium",
        fase = "Fase de Grupos"
    ),
    PartidoEntity(
        id = 6,
        equipoA = "Uruguay",
        equipoB = "Japón",
        fechaHora = ts(2026, 6, 16, 15),
        estadio = "AT&T Stadium",
        fase = "Fase de Grupos"
    ),
    // ── Cuartos de Final ─────────────────────────────────────────────────
    PartidoEntity(
        id = 7,
        equipoA = "Argentina",
        equipoB = "Francia",
        fechaHora = ts(2026, 7, 3, 15),
        estadio = "MetLife Stadium",
        fase = "Cuartos de Final"
    ),
    PartidoEntity(
        id = 8,
        equipoA = "Brasil",
        equipoB = "España",
        fechaHora = ts(2026, 7, 4, 15),
        estadio = "SoFi Stadium",
        fase = "Cuartos de Final"
    ),
    // ── Semifinales ───────────────────────────────────────────────────────
    PartidoEntity(
        id = 9,
        equipoA = "Argentina",
        equipoB = "Brasil",
        fechaHora = ts(2026, 7, 14, 15),
        estadio = "MetLife Stadium",
        fase = "Semifinal"
    ),
    // ── Final ────────────────────────────────────────────────────────────
    PartidoEntity(
        id = 10,
        equipoA = "Por definir",
        equipoB = "Por definir",
        fechaHora = ts(2026, 7, 19, 15),
        estadio = "MetLife Stadium",
        fase = "Final"
    )
)
