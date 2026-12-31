package com.fernandez.shopapp.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ShopAppColorScheme = lightColorScheme(
    primary                 = Accent,
    onPrimary               = OnAccent,
    primaryContainer        = AccentSoft,
    onPrimaryContainer      = Accent,
    secondary               = Accent,
    onSecondary             = OnAccent,
    background              = Background,
    onBackground            = TextPrimary,
    surface                 = Surface,
    onSurface               = TextPrimary,
    surfaceVariant          = Surface2,
    onSurfaceVariant        = TextSecondary,
    surfaceContainerLowest  = Surface,
    surfaceContainerLow     = Surface,
    surfaceContainer        = Surface,
    surfaceContainerHigh    = Surface,
    surfaceContainerHighest = Surface2,
    inverseSurface          = TextPrimary,
    inverseOnSurface        = Surface,
    inversePrimary          = AccentLight,
    outline                 = Border,
    outlineVariant          = BorderLight,
    error                   = Error,
    onError                 = OnAccent,
)

/** ShopApp usa siempre tema claro, independiente del sistema. */
@Composable
fun ShopAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShopAppColorScheme,
        typography  = Typography,
        shapes      = Shapes,
        content     = content,
    )
}
