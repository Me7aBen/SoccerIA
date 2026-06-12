package com.example.socceria.ui.hoy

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
import java.util.Calendar
import java.util.TimeZone

class PartidosDelDiaViewModel(private val dao: PartidoDao) : ViewModel() {

    private val rangoDia: Pair<Long, Long> = run {
        val tz = TimeZone.getDefault()
        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val inicio = cal.timeInMillis
        val fin = inicio + 24 * 60 * 60 * 1000L - 1
        inicio to fin
    }

    val uiState: StateFlow<PartidosDelDiaUiState> =
        dao.getPartidosEnRango(rangoDia.first, rangoDia.second)
            .map<List<PartidoEntity>, PartidosDelDiaUiState> { partidos ->
                if (partidos.isEmpty()) PartidosDelDiaUiState.Empty
                else PartidosDelDiaUiState.Success(partidos)
            }
            .catch { emit(PartidosDelDiaUiState.Error(it)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PartidosDelDiaUiState.Loading)

    fun actualizarResultado(id: Int, golesA: Int, golesB: Int) {
        viewModelScope.launch {
            dao.updateResultado(id, golesA, golesB, "FINALIZADO")
        }
    }
}

sealed interface PartidosDelDiaUiState {
    object Loading : PartidosDelDiaUiState
    object Empty : PartidosDelDiaUiState
    data class Success(val partidos: List<PartidoEntity>) : PartidosDelDiaUiState
    data class Error(val throwable: Throwable) : PartidosDelDiaUiState
}
