package com.example.socceria

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Today
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface TopLevelRoute : NavKey {
    val label: String
    val icon: ImageVector
}

@Serializable
data object FixtureGeneral : TopLevelRoute {
    override val label = "Fixture"
    override val icon = Icons.Default.CalendarMonth
}

@Serializable
data object PartidosDelDia : TopLevelRoute {
    override val label = "Hoy"
    override val icon = Icons.Default.Today
}

@Serializable
data object Pronosticador : TopLevelRoute {
    override val label = "Pronóstico"
    override val icon = Icons.Default.AutoAwesome
}

val TOP_LEVEL_ROUTES: List<TopLevelRoute> = listOf(FixtureGeneral, PartidosDelDia, Pronosticador)
