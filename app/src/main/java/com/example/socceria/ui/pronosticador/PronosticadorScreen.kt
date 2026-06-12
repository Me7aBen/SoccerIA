package com.example.socceria.ui.pronosticador

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.socceria.data.GeminiRepository
import com.example.socceria.data.db.AppDatabase
import com.example.socceria.data.db.PartidoEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PronosticadorScreen() {
    val context = LocalContext.current
    val vm: PronosticadorViewModel = viewModel {
        val db = AppDatabase.getInstance(context)
        PronosticadorViewModel(
            partidoDao = db.partidoDao(),
            geminiRepo = GeminiRepository(db.prediccionDao())
        )
    }

    val partidos by vm.partidos.collectAsStateWithLifecycle()
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    var expanded by remember { mutableStateOf(false) }
    var partidoSeleccionado by remember { mutableStateOf<PartidoEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Pronosticador IA",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = partidoSeleccionado
                    ?.let { "${it.equipoA} vs ${it.equipoB} · ${it.fase}" }
                    ?: "Seleccioná un partido",
                onValueChange = {},
                readOnly = true,
                label = { Text("Partido") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                if (partidos.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No hay partidos pendientes") },
                        onClick = { expanded = false }
                    )
                } else {
                    partidos.forEach { partido ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        "${partido.equipoA} vs ${partido.equipoB}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        partido.fase,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                partidoSeleccionado = partido
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Button(
            onClick = { partidoSeleccionado?.let { vm.pronosticar(it) } },
            enabled = partidoSeleccionado != null && uiState !is PronosticadorUiState.Loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null)
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text("Pronosticar")
        }

        when (val s = uiState) {
            PronosticadorUiState.Idle -> Unit

            PronosticadorUiState.Loading -> Box(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            is PronosticadorUiState.Success -> Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Pronóstico",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = s.texto,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            is PronosticadorUiState.Error -> Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = "Error: ${s.mensaje}",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}
