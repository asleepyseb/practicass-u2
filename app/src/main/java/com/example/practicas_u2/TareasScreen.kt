package com.example.practicas_u2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practicas_u2.Model.FiltroTarea
import com.example.practicas_u2.Model.Prioridad
import com.example.practicas_u2.Model.Tarea
import com.example.practicas_u2.Model.TareasUiState
import com.example.practicas_u2.ViewModel.TareasViewModel

@Composable
fun TareasRoute(
    modifier: Modifier = Modifier,
    viewModel: TareasViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TareasScreen(
        uiState = uiState,
        onTextoNuevaChange = viewModel::onTextoNuevaChange,
        onPrioridadNuevaChange = viewModel::onPrioridadNuevaChange,
        onFiltroChange = viewModel::onFiltroChange,
        onAgregarTarea = viewModel::onAgregarTarea,
        onTareaCheckedChange = viewModel::onTareaCheckedChange,
        onEliminarTarea = viewModel::onEliminarTarea,
        onSolicitarBorrarCompletadas = viewModel::onSolicitarBorrarCompletadas,
        onDismissDialogo = viewModel::onDismissDialogo,
        onConfirmarBorrarCompletadas = viewModel::onConfirmarBorrarCompletadas,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TareasScreen(
    uiState: TareasUiState,
    onTextoNuevaChange: (String) -> Unit,
    onPrioridadNuevaChange: (Prioridad) -> Unit,
    onFiltroChange: (FiltroTarea) -> Unit,
    onAgregarTarea: () -> Unit,
    onTareaCheckedChange: (Int, Boolean) -> Unit,
    onEliminarTarea: (Int) -> Unit,
    onSolicitarBorrarCompletadas: () -> Unit,
    onDismissDialogo: () -> Unit,
    onConfirmarBorrarCompletadas: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.mostrarDialogo) {
        ConfirmarBorradoDialog(
            cantidad = uiState.completadasCount,
            onConfirm = onConfirmarBorrarCompletadas,
            onDismiss = onDismissDialogo
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Mis pendientes",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = uiState.textoNueva,
                onValueChange = onTextoNuevaChange,
                label = { Text("Nueva tarea") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            FilledIconButton(
                onClick = onAgregarTarea,
                enabled = uiState.puedeAgregar,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar tarea"
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Prioridad",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Prioridad.entries.forEach { prioridad ->
                    FilterChip(
                        selected = uiState.prioridadNueva == prioridad,
                        onClick = { onPrioridadNuevaChange(prioridad) },
                        label = { Text(prioridad.etiqueta) }
                    )
                }
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FiltroTarea.entries.forEach { filtro ->
                FilterChip(
                    selected = uiState.filtro == filtro,
                    onClick = { onFiltroChange(filtro) },
                    label = { Text(filtro.etiqueta) }
                )
            }
        }

        HorizontalDivider()

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(
                items = uiState.tareasVisibles,
                key = { it.id }
            ) { tarea ->
                TareaItem(
                    tarea = tarea,
                    onCheckedChange = { checked -> onTareaCheckedChange(tarea.id, checked) },
                    onDelete = { onEliminarTarea(tarea.id) }
                )
                HorizontalDivider(thickness = 0.5.dp)
            }
        }

        Text(
            text = "${uiState.pendientesCount} pendientes de ${uiState.tareas.size}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        OutlinedButton(
            onClick = onSolicitarBorrarCompletadas,
            enabled = uiState.completadasCount > 0,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Borrar completadas")
        }
    }
}

@Composable
fun TareaItem(
    tarea: Tarea,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (fondoPrioridad, textoPrioridad) = when (tarea.prioridad) {
        Prioridad.ALTA -> Color(0xFFFDE8E8) to Color(0xFFB3261E)
        Prioridad.MEDIA -> Color(0xFFFFF4D6) to Color(0xFF9A6700)
        Prioridad.BAJA -> Color(0xFFE3F5E8) to Color(0xFF1B7A2B)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = tarea.hecha,
                onCheckedChange = onCheckedChange
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = tarea.titulo,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (tarea.hecha) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (tarea.hecha) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = fondoPrioridad
                ) {
                    Text(
                        text = tarea.prioridad.etiqueta,
                        style = MaterialTheme.typography.labelSmall,
                        color = textoPrioridad,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Eliminar tarea"
            )
        }
    }
}

@Composable
fun ConfirmarBorradoDialog(
    cantidad: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Borrar completadas") },
        text = {
            Text(
                if (cantidad == 1) {
                    "¿Deseas eliminar 1 tarea completada?"
                } else {
                    "¿Deseas eliminar las $cantidad tareas completadas?"
                }
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Borrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun TareasScreenPreview() {
    Surface {
        TareasScreen(
            uiState = TareasUiState(),
            onTextoNuevaChange = {},
            onPrioridadNuevaChange = {},
            onFiltroChange = {},
            onAgregarTarea = {},
            onTareaCheckedChange = { _, _ -> },
            onEliminarTarea = {},
            onSolicitarBorrarCompletadas = {},
            onDismissDialogo = {},
            onConfirmarBorrarCompletadas = {}
        )
    }
}