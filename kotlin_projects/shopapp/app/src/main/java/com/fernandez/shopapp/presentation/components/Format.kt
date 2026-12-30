package com.fernandez.shopapp.presentation.components

import java.util.Locale

/** Precio con dos decimales y punto, igual en cualquier idioma del celular: $49.99 */
fun formatPrice(value: Double): String = "$" + String.format(Locale.US, "%.2f", value)
