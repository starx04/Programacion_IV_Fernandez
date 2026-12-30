package com.fernandez.shopapp.presentation.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.TextSecondary

/** Estructura común de login y registro: marca, subtítulo, formulario y enlace inferior. */
@Composable
internal fun AuthLayout(
    subtitle: String,
    footerQuestion: String,
    footerAction: String,
    onFooterClick: () -> Unit,
    footerEnabled: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(32.dp))
        Text("ShopApp", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Accent)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            modifier = Modifier.padding(top = 8.dp, bottom = 36.dp),
        )
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp), content = content)
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(footerQuestion, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onFooterClick, enabled = footerEnabled) {
                Text(footerAction, color = Accent, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** Mensaje general del formulario (p. ej. credenciales incorrectas o sin conexión). */
@Composable
internal fun FormErrorBanner(message: String) {
    val shape = RoundedCornerShape(10.dp)
    Text(
        message,
        color = Error,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .background(Error.copy(alpha = 0.12f), shape)
            .padding(12.dp),
    )
}
