package com.example.practicas_u2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practicas_u2.Model.CuentaUiState
import com.example.practicas_u2.ViewModel.CuentaViewModel
import java.util.Locale

@Composable
fun CuentaRoute(
    modifier: Modifier = Modifier,
    viewModel: CuentaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CuentaScreen(
        uiState = uiState,
        onMontoChange = viewModel::onMontoChange,
        onPropinaFijaSelect = viewModel::onPropinaFijaSelect,
        onOtroSelect = viewModel::onOtroSelect,
        onPropinaSliderChange = viewModel::onPropinaSliderChange,
        onPersonasChange = viewModel::onPersonasChange,
        onRedondearChange = viewModel::onRedondearChange,
        onDivisionDesigualChange = viewModel::onDivisionDesigualChange,
        onPorcentajeEspecialChange = viewModel::onPorcentajeEspecialChange,
        modifier = modifier
    )
}

@Composable
fun CuentaScreen(
    uiState: CuentaUiState,
    onMontoChange: (String) -> Unit,
    onPropinaFijaSelect: (Int) -> Unit,
    onOtroSelect: () -> Unit,
    onPropinaSliderChange: (Int) -> Unit,
    onPersonasChange: (Int) -> Unit,
    onRedondearChange: (Boolean) -> Unit,
    onDivisionDesigualChange: (Boolean) -> Unit,
    onPorcentajeEspecialChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Cuenta dividida",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = uiState.montoTexto,
            onValueChange = onMontoChange,
            label = { Text("Monto de la cuenta") },
            prefix = { Text("$ ") },
            placeholder = { Text("0.00") },
            singleLine = true,
            isError = uiState.mostrarAvisoMonto,
            supportingText = {
                if (uiState.mostrarAvisoMonto) {
                    Text("Monto inválido, se tomará como $0.00")
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        SelectorPropina(
            porcentaje = uiState.propinaPct,
            usaOtro = uiState.usaOtro,
            onPropinaFijaSelect = onPropinaFijaSelect,
            onOtroSelect = onOtroSelect,
            onSliderChange = onPropinaSliderChange
        )

        StepperPersonas(
            personas = uiState.personas,
            onChange = onPersonasChange
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Redondear por persona",
                style = MaterialTheme.typography.titleMedium
            )
            Switch(
                checked = uiState.redondear,
                onCheckedChange = onRedondearChange
            )
        }

        if (uiState.personas > 1) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "División desigual",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Switch(
                        checked = uiState.divisionDesigual,
                        onCheckedChange = onDivisionDesigualChange
                    )
                }

                if (uiState.divisionDesigual) {
                    Text(
                        text = "Persona 1 cubre ${uiState.porcentajeEspecial} % · Resto (${uiState.personas - 1}) cubre ${100 - uiState.porcentajeEspecial} %",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = uiState.porcentajeEspecial.toFloat(),
                        onValueChange = { onPorcentajeEspecialChange(it.toInt()) },
                        valueRange = 10f..90f
                    )
                }
            }
        }

        ResultadoCuenta(
            porcentajePropina = uiState.propinaPct,
            propina = uiState.propina,
            total = uiState.totalConPropina,
            personas = uiState.personas,
            porPersona = uiState.porPersonaFinal,
            sobrante = uiState.sobranteRedondeo,
            divisionDesigual = uiState.divisionDesigual,
            pagoEspecial = uiState.pagoPersonaEspecial,
            pagoResto = uiState.pagoRestoPorPersona
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelectorPropina(
    porcentaje: Int,
    usaOtro: Boolean,
    onPropinaFijaSelect: (Int) -> Unit,
    onOtroSelect: () -> Unit,
    onSliderChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val opcionesFijas = listOf(10, 15, 20)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Propina",
            style = MaterialTheme.typography.titleMedium
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            opcionesFijas.forEach { opcion ->
                FilterChip(
                    selected = !usaOtro && porcentaje == opcion,
                    onClick = { onPropinaFijaSelect(opcion) },
                    label = { Text("$opcion %") }
                )
            }
            FilterChip(
                selected = usaOtro,
                onClick = onOtroSelect,
                label = { Text(if (usaOtro) "Otro ($porcentaje %)" else "Otro") }
            )
        }

        if (usaOtro) {
            Slider(
                value = porcentaje.toFloat(),
                onValueChange = { onSliderChange(it.toInt()) },
                valueRange = 0f..30f
            )
        }
    }
}

@Composable
fun StepperPersonas(
    personas: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Personas",
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedIconButton(
                onClick = { onChange(personas - 1) },
                enabled = personas > 1,
                shape = CircleShape,
                modifier = Modifier.size(36.dp)
            ) {
                Text("-", style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = personas.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedIconButton(
                onClick = { onChange(personas + 1) },
                enabled = personas < 20,
                shape = CircleShape,
                modifier = Modifier.size(36.dp)
            ) {
                Text("+", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun ResultadoCuenta(
    porcentajePropina: Int,
    propina: Double,
    total: Double,
    personas: Int,
    porPersona: Double,
    sobrante: Double?,
    divisionDesigual: Boolean,
    pagoEspecial: Double,
    pagoResto: Double,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Propina ($porcentajePropina %)")
                Text(
                    text = formatearMoneda(propina),
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total con propina")
                Text(
                    text = formatearMoneda(total),
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider()

            if (divisionDesigual && personas > 1) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Persona 1 paga: ${formatearMoneda(pagoEspecial)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Cada una de las otras ${personas - 1} paga: ${formatearMoneda(pagoResto)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Cada quien paga",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatearMoneda(porPersona),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (personas == 1) "entre 1 persona" else "entre $personas personas",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (sobrante != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sobrante por redondeo: ${formatearMoneda(sobrante)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun formatearMoneda(valor: Double): String {
    return String.format(Locale.US, "$%,.2f", valor)
}

@Preview(showBackground = true)
@Composable
private fun CuentaScreenPreview() {
    Surface {
        CuentaScreen(
            uiState = CuentaUiState(
                montoTexto = "1250.00",
                propinaPct = 20,
                personas = 5,
                redondear = true
            ),
            onMontoChange = {},
            onPropinaFijaSelect = {},
            onOtroSelect = {},
            onPropinaSliderChange = {},
            onPersonasChange = {},
            onRedondearChange = {},
            onDivisionDesigualChange = {},
            onPorcentajeEspecialChange = {}
        )
    }
}