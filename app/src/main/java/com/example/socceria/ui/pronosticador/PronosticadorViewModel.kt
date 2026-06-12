package com.example.socceria.ui.pronosticador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.socceria.data.GeminiRepository
import com.example.socceria.data.db.PartidoDao
import com.example.socceria.data.db.PartidoEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PronosticadorViewModel(
    private val partidoDao: PartidoDao,
    private val geminiRepo: GeminiRepository
) : ViewModel() {

    val partidos: StateFlow<List<PartidoEntity>> = partidoDao.getAll()
        .map { lista -> lista.filter { it.estado == "PENDIENTE" } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow<PronosticadorUiState>(PronosticadorUiState.Idle)
    val uiState: StateFlow<PronosticadorUiState> = _uiState

    fun pronosticar(partido: PartidoEntity) {
        _uiState.update { PronosticadorUiState.Loading }
        viewModelScope.launch {
            runCatching { geminiRepo.getPrediction(partido) }
                .onSuccess { texto -> _uiState.update { PronosticadorUiState.Success(texto) } }
                .onFailure { err -> _uiState.update { PronosticadorUiState.Error(err.message ?: "Error desconocido") } }
        }
    }
}

sealed interface PronosticadorUiState {
    object Idle : PronosticadorUiState
    object Loading : PronosticadorUiState
    data class Success(val texto: String) : PronosticadorUiState
    data class Error(val mensaje: String) : PronosticadorUiState
}
