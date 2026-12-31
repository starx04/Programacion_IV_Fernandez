package com.fernandez.shopapp.presentation.ui.admin.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.theme.BorderLight
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary
import androidx.compose.material3.Surface as MaterialSurface

/** Indicador del dashboard. Con [alert] el subtítulo se marca en rojo. */
@Composable
fun KpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    alert: Boolean = false,
) {
    MaterialSurface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = Surface,
        border = BorderStroke(1.dp, BorderLight),
        modifier = modifier,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    Modifier.size(40.dp).background(color.copy(alpha = 0.15f), MaterialTheme.shapes.medium),
                    contentAlignment = Alignment.Center,
                ) { Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp)) }
                if (alert) Icon(Icons.Filled.Warning, contentDescription = "Requiere atención", tint = Error, modifier = Modifier.size(20.dp))
            }
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
            Text(title, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
            // Se reserva la línea aunque no haya subtítulo, para que las tarjetas queden parejas.
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = if (alert) Error else TextSecondary, maxLines = 1)
        }
    }
}
