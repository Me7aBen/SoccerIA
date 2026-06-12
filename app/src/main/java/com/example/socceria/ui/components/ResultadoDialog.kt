package com.example.socceria.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.socceria.data.db.PartidoEntity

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
