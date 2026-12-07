package com.example.practicas_u2.Model

data class CarritoUiState(
    val catalogo: List<Producto> = listOf(
        Producto(1, "Tortillas 1 kg", 24.00),
        Producto(2, "Leche 1 L", 27.50),
        Producto(3, "Huevo 12 pz", 52.00),
        Producto(4, "Frijol 1 kg", 30.00),
        Producto(5, "Pan de caja", 45.00),
        Producto(6, "Aceite 1 L", 48.00)
    ),
    val cantidades: Map<Int, Int> = emptyMap(),
    val pedidoConfirmado: Boolean = false
) {
    val articulosTotal: Int
        get() = cantidades.values.sum()

    val subtotal: Double
        get() = catalogo.sumOf { producto ->
            val cant = cantidades[producto.id] ?: 0
            producto.precio * cant
        }

    val descuento: Double
        get() = if (subtotal >= 200.0) subtotal * 0.10 else 0.0

    val subtotalConDescuento: Double
        get() = subtotal - descuento

    val envio: Double
        get() = when {
            articulosTotal == 0 -> 0.0
            subtotalConDescuento >= 150.0 -> 0.0
            else -> 25.0
        }

    val total: Double
        get() = subtotalConDescuento + envio
}
