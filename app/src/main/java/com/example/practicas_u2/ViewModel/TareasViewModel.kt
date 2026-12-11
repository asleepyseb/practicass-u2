package com.example.practicas_u2.ViewModel

import androidx.lifecycle.ViewModel
import com.example.practicas_u2.Model.FiltroTarea
import com.example.practicas_u2.Model.Prioridad
import com.example.practicas_u2.Model.Tarea
import com.example.practicas_u2.Model.TareasUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TareasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TareasUiState())
    val uiState: StateFlow<TareasUiState> = _uiState.asStateFlow()

    private var siguienteId = 5

    fun onTextoNuevaChange(nuevoTexto: String) {
        _uiState.update { it.copy(textoNueva = nuevoTexto) }
    }

    fun onPrioridadNuevaChange(nuevaPrioridad: Prioridad) {
        _uiState.update { it.copy(prioridadNueva = nuevaPrioridad) }
    }

    fun onFiltroChange(nuevoFiltro: FiltroTarea) {
        _uiState.update { it.copy(filtro = nuevoFiltro) }
    }

    fun onAgregarTarea() {
        _uiState.update { state ->
            val limpio = state.textoNueva.trim()
            if (limpio.isEmpty()) return@update state

            val nueva = Tarea(
                id = siguienteId++,
                titulo = limpio,
                prioridad = state.prioridadNueva,
                hecha = false
            )

            state.copy(
                tareas = state.tareas + nueva,
                textoNueva = ""
            )
        }
    }

    fun onTareaCheckedChange(id: Int, hecha: Boolean) {
        _uiState.update { state ->
            state.copy(
                tareas = state.tareas.map { tarea ->
                    if (tarea.id == id) tarea.copy(hecha = hecha) else tarea
                }
            )
        }
    }

    fun onEliminarTarea(id: Int) {
        _uiState.update { state ->
            state.copy(
                tareas = state.tareas.filterNot { it.id == id }
            )
        }
    }

    fun onSolicitarBorrarCompletadas() {
        _uiState.update { state ->
            if (state.completadasCount > 0) {
                state.copy(mostrarDialogo = true)
            } else {
                state
            }
        }
    }

    fun onDismissDialogo() {
        _uiState.update { it.copy(mostrarDialogo = false) }
    }

    fun onConfirmarBorrarCompletadas() {
        _uiState.update { state ->
            state.copy(
                tareas = state.tareas.filterNot { it.hecha },
                mostrarDialogo = false
            )
        }
    }
}