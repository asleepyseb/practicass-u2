package com.example.practicas_u2.Model

import kotlin.math.ceil

data class CuentaUiState(
    val montoTexto: String = "",
    val propinaPct: Int = 20,
    val usaOtro: Boolean = false,
    val personas: Int = 5,
    val redondear: Boolean = true,
    val divisionDesigual: Boolean = false,
    val porcentajeEspecial: Int = 50
) {
    val montoLimpio: String
        get() = montoTexto.replace(",", "").trim()

    val montoValido: Boolean
        get() = montoLimpio.isNotEmpty() && montoLimpio.toDoubleOrNull() != null && (montoLimpio.toDoubleOrNull() ?: -1.0) >= 0.0

    val mostrarAvisoMonto: Boolean
        get() = montoLimpio.isNotEmpty() && !montoValido

    val montoBase: Double
        get() = if (montoValido) montoLimpio.toDouble() else 0.0

    val propina: Double
        get() = montoBase * (propinaPct / 100.0)

    val totalConPropina: Double
        get() = montoBase + propina

    val porPersonaExacto: Double
        get() = if (personas > 0) totalConPropina / personas else 0.0

    val porPersonaFinal: Double
        get() = if (redondear && totalConPropina > 0.0) {
            ceil(porPersonaExacto)
        } else {
            porPersonaExacto
        }

    val sobranteRedondeo: Double?
        get() = if (redondear && totalConPropina > 0.0) {
            ((porPersonaFinal * personas) - totalConPropina).coerceAtLeast(0.0)
        } else {
            null
        }

    // Cálculo derivado para el reto extra: División desigual (1 persona paga X %, el resto se reparte equitativamente)
    val pagoPersonaEspecial: Double
        get() {
            val exacto = totalConPropina * (porcentajeEspecial / 100.0)
            return if (redondear && exacto > 0.0) ceil(exacto) else exacto
        }

    val pagoRestoPorPersona: Double
        get() {
            if (personas <= 1) return 0.0
            val restante = (totalConPropina - (totalConPropina * (porcentajeEspecial / 100.0))).coerceAtLeast(0.0)
            val exacto = restante / (personas - 1)
            return if (redondear && exacto > 0.0) ceil(exacto) else exacto
        }
}