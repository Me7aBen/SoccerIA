package com.example.socceria.ui.fixture

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.socceria.data.db.AppDatabase
import com.example.socceria.data.db.PartidoEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FixtureGeneralScreen() {
    val context = LocalContext.current
    val vm: FixtureGeneralViewModel = viewModel {
        FixtureGeneralViewModel(AppDatabase.getInstance(context).partidoDao())
    }
    val state by vm.uiState.collectAsStateWithLifecycle()

    var partidoSeleccionado by remember { mutableStateOf<PartidoEntity?>(null) }

    when (val s = state) {
        FixtureUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is FixtureUiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Error: ${s.throwable.message}")
        }
        is FixtureUiState.Success -> {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                s.partidos.forEach { (fase, partidos) ->
                    stickyHeader {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = fase,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                    items(partidos, key = { it.id }) { partido ->
                        PartidoCard(
                            partido = partido,
                            onClick = {
                                if (partido.estado == "PENDIENTE") {
                                    partidoSeleccionado = partido
                                }
                            }
                        )
                    }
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
private fun PartidoCard(partido: PartidoEntity, onClick: () -> Unit) {
    val sdf = remember { SimpleDateFormat("dd MMM · HH:mm", Locale("es")) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clickable(enabled = partido.estado == "PENDIENTE", onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${partido.equipoA}  vs  ${partido.equipoB}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = sdf.format(Date(partido.fechaHora)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = partido.estadio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
fun ResultadoDialog(
    partido: PartidoEntity,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var golesAText by remember { mutableStateOf("") }
    var golesBText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cargar resultado") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${partido.equipoA}  vs  ${partido.equipoB}")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = golesAText,
                        onValueChange = { if (it.length <= 2) golesAText = it.filter { c -> c.isDigit() } },
                        label = { Text(partido.equipoA) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = golesBText,
                        onValueChange = { if (it.length <= 2) golesBText = it.filter { c -> c.isDigit() } },
                        label = { Text(partido.equipoB) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val a = golesAText.toIntOrNull() ?: return@TextButton
                    val b = golesBText.toIntOrNull() ?: return@TextButton
                    onConfirm(a, b)
                }
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
