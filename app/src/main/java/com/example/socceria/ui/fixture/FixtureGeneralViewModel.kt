package com.example.socceria.ui.fixture

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.socceria.data.db.PartidoDao
import com.example.socceria.data.db.PartidoEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FixtureGeneralViewModel(private val dao: PartidoDao) : ViewModel() {

    val uiState: StateFlow<FixtureUiState> = dao.getAll()
        .map<List<PartidoEntity>, FixtureUiState> { partidos ->
            val grouped = partidos.groupBy { it.fase }
            FixtureUiState.Success(grouped)
        }
        .catch { emit(FixtureUiState.Error(it)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FixtureUiState.Loading)

    fun actualizarResultado(id: Int, golesA: Int, golesB: Int) {
        viewModelScope.launch {
            dao.updateResultado(id, golesA, golesB, "FINALIZADO")
        }
    }
}

sealed interface FixtureUiState {
    object Loading : FixtureUiState
    data class Success(val partidos: Map<String, List<PartidoEntity>>) : FixtureUiState
    data class Error(val throwable: Throwable) : FixtureUiState
}
