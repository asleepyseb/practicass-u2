package com.example.practicas_u2.Model

enum class Prioridad(val etiqueta: String, val orden: Int) {
    ALTA("Alta", 0),
    MEDIA("Media", 1),
    BAJA("Baja", 2)
}

enum class FiltroTarea(val etiqueta: String) {
    TODAS("Todas"),
    PENDIENTES("Pendientes"),
    HECHAS("Hechas")
}

data class Tarea(
    val id: Int,
    val titulo: String,
    val prioridad: Prioridad,
    val hecha: Boolean = false
)

data class TareasUiState(
    val tareas: List<Tarea> = listOf(
        Tarea(1, "Entregar proyecto POO", Prioridad.ALTA, hecha = false),
        Tarea(2, "Leer capítulo 4", Prioridad.BAJA, hecha = true),
        Tarea(3, "Taller de cálculo", Prioridad.MEDIA, hecha = false),
        Tarea(4, "Preparar exposición", Prioridad.MEDIA, hecha = false)
    ),
    val textoNueva: String = "",
    val prioridadNueva: Prioridad = Prioridad.ALTA,
    val filtro: FiltroTarea = FiltroTarea.TODAS,
    val mostrarDialogo: Boolean = false
) {
    val pendientesCount: Int
        get() = tareas.count { !it.hecha }

    val completadasCount: Int
        get() = tareas.count { it.hecha }

    val puedeAgregar: Boolean
        get() = textoNueva.trim().isNotEmpty()

    val tareasVisibles: List<Tarea>
        get() = tareas
            .filter { tarea ->
                when (filtro) {
                    FiltroTarea.TODAS -> true
                    FiltroTarea.PENDIENTES -> !tarea.hecha
                    FiltroTarea.HECHAS -> tarea.hecha
                }
            }
            .sortedBy { it.prioridad.orden }
}