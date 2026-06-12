package com.example.socceria.data

import com.example.socceria.BuildConfig
import com.example.socceria.data.db.PartidoEntity
import com.example.socceria.data.db.PrediccionDao
import com.example.socceria.data.db.PrediccionEntity
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.flow.first

class GeminiRepository(private val prediccionDao: PrediccionDao) {

    private val model = GenerativeModel(
        modelName = "gemini-2.0-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    suspend fun getPrediction(partido: PartidoEntity): String {
        val cached = prediccionDao.getByPartidoId(partido.id).first()
        val ttl = 24 * 60 * 60 * 1000L
        if (cached != null && System.currentTimeMillis() - cached.generadaEn < ttl) {
            return cached.texto
        }

        val prompt = """
            Analiza el partido de fútbol: ${partido.equipoA} vs ${partido.equipoB}.
            Fase: ${partido.fase}. Estadio: ${partido.estadio}.
            Da un pronóstico del resultado final con justificación breve en español.
            Formato estricto:
            Resultado probable: X-Y
            Análisis: [máximo 3 oraciones]
        """.trimIndent()

        val response = model.generateContent(prompt)
        val texto = response.text ?: "No se pudo generar un pronóstico."

        prediccionDao.insert(
            PrediccionEntity(
                partidoId = partido.id,
                texto = texto,
                generadaEn = System.currentTimeMillis()
            )
        )
        return texto
    }
}
