package com.fernandez.shopapp.theme

import androidx.compose.ui.graphics.Color

// Paleta clara de ShopApp. Los colores de texto e iconos cumplen un contraste mínimo de 4.5:1
// sobre los fondos (lo comprueba ThemeContrastTest).
val Background    = Color(0xFFF7F7FA)
val Surface       = Color(0xFFFFFFFF)
val Surface2      = Color(0xFFEFEFF4)
val Border        = Color(0xFFCFCFDB)
val BorderLight   = Color(0xFFE4E4EC)

val TextPrimary   = Color(0xFF16161F)
val TextSecondary = Color(0xFF55556A)
/** Solo para adornos y elementos deshabilitados, no para texto que haya que leer. */
val TextFaint     = Color(0xFF9A9AAE)

val Accent        = Color(0xFF7D5700)
val AccentLight   = Color(0xFFF0C96E)
val AccentSoft    = Color(0xFFFBF0D6)
val OnAccent      = Color(0xFFFFFFFF)

val Success       = Color(0xFF136C34)
val Warning       = Color(0xFF9A4406)
val Error         = Color(0xFFB3261E)
val Info          = Color(0xFF1D4ED8)

// Estados de pedido
val StatusPending   = Warning
val StatusConfirmed = Info
val StatusShipped   = Color(0xFF6D28D9)
val StatusDelivered = Success
val StatusCancelled = Error
