# SoccerIA - Documento de Requisitos (Simplificado)

## 1. Propósito de la App
SoccerIA permite gestionar el fixture del mundial localmente, permitiendo al usuario registrar resultados de partidos y obtener pronósticos inteligentes basados en IA.

## 2. Funcionalidades Principales
*   **Gestión de Fixture:** Visualización completa de los partidos.
*   **Registro de Resultados:** Carga manual de goles e información de partidos.
*   **Persistencia Local:** Todos los datos del fixture y resultados se guardan en el dispositivo.
*   **Generador de Pronósticos:** Integración con Gemini SDK para analizar partidos próximos y sugerir resultados.

## 3. Pantallas Principales
1.  **[Fixture General]:** Lista de todos los partidos agrupados por fecha/fase.
2.  **[Partidos del Día]:** Vista filtrada con los encuentros de la fecha actual.
3.  **[Pronosticador]:** Interfaz para consultar a la IA sobre un partido específico y ver su análisis.

## 4. Datos a Persistir (Room Database)
*   **Partido:** ID, Equipo A, Equipo B, Fecha/Hora, Estadio, Fase.
*   **Resultado:** Goles Equipo A, Goles Equipo B, Estado (Pendiente/Finalizado).
*   **Predicciones:** Cache de las predicciones generadas por Gemini para ahorrar tokens/consultas.

## 5. Stack Tecnológico
*   **Lenguaje:** Kotlin
*   **UI:** Jetpack Compose
*   **DB:** Room
*   **IA:** Gemini SDK
