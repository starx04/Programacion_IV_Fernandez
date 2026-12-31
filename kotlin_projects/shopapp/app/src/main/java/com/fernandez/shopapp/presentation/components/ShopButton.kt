package com.fernandez.shopapp.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Border
import com.fernandez.shopapp.theme.OnAccent
import com.fernandez.shopapp.theme.TextFaint
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary

/** Botón principal dorado. Con [loading] muestra un spinner y no acepta clics. */
@Composable
fun ShopButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.fillMaxWidth().height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Accent,
            contentColor = OnAccent,
            // Mientras carga conserva el dorado; deshabilitado se ve gris.
            disabledContainerColor = if (loading) Accent else Border,
            disabledContentColor = if (loading) OnAccent else TextSecondary,
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(22.dp), color = OnAccent, strokeWidth = 2.dp)
        } else {
            Text(text, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Botón secundario con borde, para acciones menos importantes. */
@Composable
fun ShopOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(52.dp),
        border = ButtonDefaults.outlinedButtonBorder(enabled).copy(
            brush = androidx.compose.ui.graphics.SolidColor(if (enabled) Border else TextFaint),
        ),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
    ) {
        Text(text, fontWeight = FontWeight.Medium)
    }
}
