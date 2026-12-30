package com.fernandez.shopapp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fernandez.shopapp.domain.model.Category
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.Border
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.ShopAppTheme
import com.fernandez.shopapp.theme.Success
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary

/** Estado de la prueba de conexión con el backend. */
sealed interface ConnectionStatus {
    data object Connecting : ConnectionStatus
    data class Connected(val categories: List<Category>) : ConnectionStatus
    data class Failed(val message: String) : ConnectionStatus
}

/**
 * Confirma que Retrofit + Hilt + interceptores llegan al backend.
 * [header] y [footer] permiten reutilizarla como inicio provisional tras el login.
 */
@Composable
fun VerificationScreen(
    status: ConnectionStatus,
    subtitle: String = "Checkpoint 02 · Conexión con el backend",
    header: @Composable () -> Unit = {},
    footer: @Composable () -> Unit = {},
) {
    Box(Modifier.fillMaxSize().background(Background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 56.dp, start = 24.dp, end = 24.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("ShopApp", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Accent)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp),
            )
            header()

            EnvironmentCard(
                listOf(
                    "Retrofit + OkHttp" to "✓",
                    "Hilt (KSP)" to "✓",
                    "Bearer + refresh token" to "✓",
                    "DataStore (sesión)" to "✓",
                    "API URL" to BuildConfig.API_BASE_URL,
                ),
            )
            Spacer(Modifier.height(24.dp))

            when (status) {
                ConnectionStatus.Connecting -> Text("Conectando…", color = TextSecondary)
                is ConnectionStatus.Failed -> Text("✘ ${status.message}", color = Error)
                is ConnectionStatus.Connected -> {
                    Text(
                        "✔ ${status.categories.size} categorías recibidas del backend",
                        color = Success,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(12.dp))
                    status.categories.take(5).forEach { cat ->
                        Text(
                            "• ${cat.name} (${cat.totalProducts} productos)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                }
            }
            footer()
        }
    }
}

@Composable
private fun EnvironmentCard(items: List<Pair<String, String>>) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .background(Surface, shape)
            .border(1.dp, Border, shape)
            .padding(16.dp),
    ) {
        Text(
            "ESTADO DEL ENTORNO",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        items.forEachIndexed { i, (label, value) ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(label, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                Text(value, color = Accent, style = MaterialTheme.typography.bodyMedium)
            }
            if (i < items.lastIndex) HorizontalDivider(color = Border)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VerificationScreenPreview() {
    ShopAppTheme {
        VerificationScreen(
            ConnectionStatus.Connected(
                listOf(Category(1, "Electrónica", "electronica", "", true, 12, "")),
            ),
        )
    }
}
