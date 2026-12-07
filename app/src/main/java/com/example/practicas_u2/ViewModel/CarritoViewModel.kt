package com.example.practicas_u2.ViewModel

import androidx.lifecycle.ViewModel
import com.example.practicas_u2.Model.CarritoUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CarritoViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CarritoUiState())
    val uiState: StateFlow<CarritoUiState> = _uiState.asStateFlow()

    fun onIncrementarCantidad(productoId: Int) {
        _uiState.update { state ->
            val actual = state.cantidades[productoId] ?: 0
            if (actual < 10) {
                val nuevasCantidades = state.cantidades.toMutableMap()
                nuevasCantidades[productoId] = actual + 1
                state.copy(cantidades = nuevasCantidades)
            } else {
                state
            }
        }
    }

    fun onDecrementarCantidad(productoId: Int) {
        _uiState.update { state ->
            val actual = state.cantidades[productoId] ?: 0
            if (actual > 0) {
                val nuevasCantidades = state.cantidades.toMutableMap()
                val nuevaCantidad = actual - 1
                if (nuevaCantidad == 0) {
                    nuevasCantidades.remove(productoId)
                } else {
                    nuevasCantidades[productoId] = nuevaCantidad
                }
                state.copy(cantidades = nuevasCantidades)
            } else {
                state
            }
        }
    }

    fun onVaciarCarrito() {
        _uiState.update { state ->
            state.copy(cantidades = emptyMap(), pedidoConfirmado = false)
        }
    }

    fun onConfirmarPedido() {
        _uiState.update { state ->
            if (state.articulosTotal > 0) {
                state.copy(pedidoConfirmado = true)
            } else {
                state
            }
        }
    }

    fun onNuevoPedido() {
        _uiState.update {
            CarritoUiState()
        }
    }
}
