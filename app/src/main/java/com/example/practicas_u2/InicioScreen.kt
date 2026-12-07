package com.example.practicas_u2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practicas_u2.Model.CarritoUiState
import com.example.practicas_u2.Model.Producto
import com.example.practicas_u2.ViewModel.CarritoViewModel
import com.example.practicas_u2.ui.theme.Practicasu2Theme

@Composable
fun InicioScreen(
    modifier: Modifier = Modifier,
    viewModel: CarritoViewModel = viewModel()
) {
    CarritoRoute(
        modifier = modifier,
        viewModel = viewModel
    )
}

@Composable
fun CarritoRoute(
    modifier: Modifier = Modifier,
    viewModel: CarritoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CarritoScreen(
        uiState = uiState,
        onIncrementar = viewModel::onIncrementarCantidad,
        onDecrementar = viewModel::onDecrementarCantidad,
        onVaciar = viewModel::onVaciarCarrito,
        onConfirmar = viewModel::onConfirmarPedido,
        onNuevoPedido = viewModel::onNuevoPedido,
        modifier = modifier
    )
}

@Composable
fun CarritoScreen(
    uiState: CarritoUiState,
    onIncrementar: (Int) -> Unit,
    onDecrementar: (Int) -> Unit,
    onVaciar: () -> Unit,
    onConfirmar: () -> Unit,
    onNuevoPedido: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.pedidoConfirmado) {
        PedidoConfirmadoScreen(
            uiState = uiState,
            onNuevoPedido = onNuevoPedido,
            modifier = modifier
        )
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Tienda Don Pepe",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Selecciona tus productos",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(uiState.catalogo) { producto ->
                    val cantidad = uiState.cantidades[producto.id] ?: 0
                    ProductoItem(
                        producto = producto,
                        cantidad = cantidad,
                        onIncrementar = { onIncrementar(producto.id) },
                        onDecrementar = { onDecrementar(producto.id) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ResumenCarrito(
                articulos = uiState.articulosTotal,
                subtotal = uiState.subtotal,
                descuento = uiState.descuento,
                envio = uiState.envio,
                total = uiState.total
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onVaciar,
                    enabled = uiState.articulosTotal > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Vaciar")
                }

                Button(
                    onClick = onConfirmar,
                    enabled = uiState.articulosTotal > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Confirmar pedido")
                }
            }
        }
    }
}

@Composable
fun ProductoItem(
    producto: Producto,
    cantidad: Int,
    onIncrementar: () -> Unit,
    onDecrementar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = producto.nombre,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "$${"%.2f".format(producto.precio)} c/u",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onDecrementar,
                enabled = cantidad > 0
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Menos"
                )
            }
            Text(
                text = "$cantidad",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(
                onClick = onIncrementar,
                enabled = cantidad < 10
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Más"
                )
            }
        }
    }
}

@Composable
fun ResumenCarrito(
    articulos: Int,
    subtotal: Double,
    descuento: Double,
    envio: Double,
    total: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            FilaResumen("Artículos", "$articulos")
            FilaResumen("Subtotal", "$${"%.2f".format(subtotal)}")
            if (descuento > 0) {
                FilaResumen(
                    etiqueta = "Descuento 10%",
                    valor = "-$${"%.2f".format(descuento)}",
                    colorValor = Color(0xFF1B7A2B)
                )
            }
            FilaResumen(
                etiqueta = "Envío",
                valor = if (envio == 0.0) "GRATIS" else "$${"%.2f".format(envio)}",
                colorValor = if (envio == 0.0) Color(0xFF1B7A2B) else Color.Unspecified
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "TOTAL",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "$${"%.2f".format(total)}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun FilaResumen(
    etiqueta: String,
    valor: String,
    colorValor: Color = Color.Unspecified
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = etiqueta, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            color = colorValor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PedidoConfirmadoScreen(
    uiState: CarritoUiState,
    onNuevoPedido: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "¡Pedido Confirmado!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tu pedido se ha procesado con éxito.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Resumen del pedido:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                FilaResumen("Artículos comprados", "${uiState.articulosTotal}")
                FilaResumen("Monto total pagado", "$${"%.2f".format(uiState.total)}")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onNuevoPedido,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Realizar nuevo pedido")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CarritoScreenPreview() {
    Practicasu2Theme {
        Surface {
            CarritoScreen(
                uiState = CarritoUiState(
                    cantidades = mapOf(1 to 2, 3 to 1)
                ),
                onIncrementar = {},
                onDecrementar = {},
                onVaciar = {},
                onConfirmar = {},
                onNuevoPedido = {}
            )
        }
    }
}
