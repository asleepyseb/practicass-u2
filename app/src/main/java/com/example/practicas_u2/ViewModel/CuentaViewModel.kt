package com.example.practicas_u2.ViewModel

import androidx.lifecycle.ViewModel
import com.example.practicas_u2.Model.CuentaUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CuentaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CuentaUiState())
    val uiState: StateFlow<CuentaUiState> = _uiState.asStateFlow()

    fun onMontoChange(nuevoTexto: String) {
        _uiState.update { it.copy(montoTexto = nuevoTexto) }
    }

    fun onPropinaFijaSelect(porcentaje: Int) {
        _uiState.update {
            it.copy(
                propinaPct = porcentaje.coerceIn(0, 30),
                usaOtro = false
            )
        }
    }

    fun onOtroSelect() {
        _uiState.update { it.copy(usaOtro = true) }
    }

    fun onPropinaSliderChange(nuevoPorcentaje: Int) {
        _uiState.update {
            it.copy(
                propinaPct = nuevoPorcentaje.coerceIn(0, 30),
                usaOtro = true
            )
        }
    }

    fun onPersonasChange(nuevasPersonas: Int) {
        val clamped = nuevasPersonas.coerceIn(1, 20)
        _uiState.update { state ->
            state.copy(
                personas = clamped,
                divisionDesigual = if (clamped == 1) false else state.divisionDesigual
            )
        }
    }

    fun onRedondearChange(activado: Boolean) {
        _uiState.update { it.copy(redondear = activado) }
    }

    fun onDivisionDesigualChange(activado: Boolean) {
        _uiState.update { state ->
            if (state.personas > 1) {
                state.copy(divisionDesigual = activado)
            } else {
                state.copy(divisionDesigual = false)
            }
        }
    }

    fun onPorcentajeEspecialChange(nuevoPorcentaje: Int) {
        _uiState.update {
            it.copy(porcentajeEspecial = nuevoPorcentaje.coerceIn(10, 90))
        }
    }
}