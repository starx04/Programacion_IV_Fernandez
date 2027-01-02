package com.fernandez.shopapp.presentation.components

import java.util.Locale

/** Precio con dos decimales y punto, igual en cualquier idioma del celular: $49.99 */
fun formatPrice(value: Double): String = "$" + String.format(Locale.US, "%.2f", value)

/** "1 usuario", "38 usuarios" o, con un filtro aplicado, "1 de 38 usuarios". */
fun countLabel(shown: Int, total: Int = shown, one: String, many: String): String {
    val noun = if (total == 1) one else many
    return if (shown == total) "$total $noun" else "$shown de $total $noun"
}
