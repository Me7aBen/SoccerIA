package com.example.socceria.ui.hoy

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.socceria.data.db.AppDatabase
import com.example.socceria.data.db.PartidoEntity
import com.example.socceria.ui.components.ResultadoDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PartidosDelDiaScreen() {
    val context = LocalContext.current
    val vm: PartidosDelDiaViewModel = viewModel {
        PartidosDelDiaViewModel(AppDatabase.getInstance(context).partidoDao())
    }
    val state by vm.uiState.collectAsStateWithLifecycle()

    var partidoSeleccionado by remember { mutableStateOf<PartidoEntity?>(null) }

    val fechaHeader = remember {
        SimpleDateFormat("EEEE, dd 'de' MMMM", Locale("es")).format(Date()).replaceFirstChar { it.uppercase() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = fechaHeader,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }

        when (val s = state) {
            PartidosDelDiaUiState.Loading -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            PartidosDelDiaUiState.Empty -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SportsSoccer,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "No hay partidos hoy",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Revisá el fixture completo en la pestaña Fixture",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            is PartidosDelDiaUiState.Error -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text("Error: ${s.throwable.message}") }

            is PartidosDelDiaUiState.Success -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(s.partidos, key = { it.id }) { partido ->
                    PartidoHoyCard(
                        partido = partido,
                        onClick = { if (partido.estado == "PENDIENTE") partidoSeleccionado = partido }
                    )
                }
            }
        }
    }

    partidoSeleccionado?.let { partido ->
        ResultadoDialog(
            partido = partido,
            onConfirm = { golesA, golesB ->
                vm.actualizarResultado(partido.id, golesA, golesB)
                partidoSeleccionado = null
            },
            onDismiss = { partidoSeleccionado = null }
        )
    }
}

@Composable
private fun PartidoHoyCard(partido: PartidoEntity, onClick: () -> Unit) {
    val sdf = remember { SimpleDateFormat("HH:mm", Locale("es")) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable(enabled = partido.estado == "PENDIENTE", onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${partido.equipoA}  vs  ${partido.equipoB}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${sdf.format(Date(partido.fechaHora))} · ${partido.estadio}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = partido.fase,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(8.dp))
            if (partido.estado == "FINALIZADO") {
                Text(
                    text = "${partido.golesA} - ${partido.golesB}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = Color(0xFFE0E0E0)
                ) {
                    Text(
                        text = "Pendiente",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
