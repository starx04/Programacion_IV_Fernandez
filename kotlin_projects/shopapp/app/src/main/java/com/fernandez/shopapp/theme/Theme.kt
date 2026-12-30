package com.fernandez.shopapp.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ShopAppColorScheme = darkColorScheme(
    primary            = Accent,
    onPrimary          = AccentOnDark,
    primaryContainer   = AccentDark,
    onPrimaryContainer = TextPrimary,
    secondary          = AccentLight,
    onSecondary        = AccentOnDark,
    background         = Background,
    onBackground       = TextPrimary,
    surface            = Surface,
    onSurface          = TextPrimary,
    surfaceVariant     = Surface2,
    onSurfaceVariant   = TextSecondary,
    outline            = Border,
    outlineVariant     = BorderLight,
    error              = Error,
    onError            = TextPrimary,
)

/** ShopApp usa siempre tema oscuro, independiente del sistema. */
@Composable
fun ShopAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShopAppColorScheme,
        typography  = Typography,
        shapes      = Shapes,
        content     = content,
    )
}
