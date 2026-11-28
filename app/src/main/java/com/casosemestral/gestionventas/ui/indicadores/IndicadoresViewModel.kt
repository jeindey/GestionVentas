package com.casosemestral.gestionventas.ui.indicadores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.casosemestral.gestionventas.data.repository.IndicadoresRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

// ViewModel para gestionar la consulta y estado de indicadores económicos
class IndicadoresViewModel(
    private val repository: IndicadoresRepository = IndicadoresRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(IndicadoresUiState())
    val uiState: StateFlow<IndicadoresUiState> = _uiState.asStateFlow()

    init {
        cargarIndicadores()
    }

    fun cargarIndicadores() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }

            repository.obtenerIndicadores().fold(
                onSuccess = { dto ->
                    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            ufValor = dto.uf?.valor?.let { v -> formatoMoneda.format(v) } ?: "N/D",
                            dolarValor = dto.dolar?.valor?.let { v -> formatoMoneda.format(v) } ?: "N/D",
                            euroValor = dto.euro?.valor?.let { v -> formatoMoneda.format(v) } ?: "N/D",
                            fechaActualizacion = dto.fecha?.take(10) ?: "",
                            error = null
                        )
                    }
                },
                onFailure = { ex ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            error = "Error al obtener indicadores (" + (ex.localizedMessage ?: "Conexión no disponible") + ")"
                        )
                    }
                }
            )
        }
    }
}