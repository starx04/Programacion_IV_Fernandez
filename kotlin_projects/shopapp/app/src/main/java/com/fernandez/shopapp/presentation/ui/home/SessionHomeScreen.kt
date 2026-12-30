package com.fernandez.shopapp.presentation.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.VerificationScreen
import com.fernandez.shopapp.domain.model.LoggedUser
import com.fernandez.shopapp.presentation.components.ShopOutlinedButton
import com.fernandez.shopapp.presentation.viewmodel.ConnectionViewModel
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Border
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary

/**
 * Checkpoint 03: destino tras iniciar sesión. Muestra el usuario, vuelve a probar la conexión
 * (ahora con el Bearer token) y permite cerrar sesión. En el checkpoint 04 lo reemplaza el Home real.
 */
@Composable
fun SessionHomeScreen(
    user: LoggedUser,
    onLogout: () -> Unit,
    viewModel: ConnectionViewModel = hiltViewModel(),
) {
    val status by viewModel.status.collectAsStateWithLifecycle()

    VerificationScreen(
        status = status,
        subtitle = "Checkpoint 03 · Sesión iniciada",
        header = {
            UserCard(user)
            Spacer(Modifier.height(16.dp))
        },
        footer = {
            Spacer(Modifier.height(32.dp))
            ShopOutlinedButton("Cerrar sesión", onClick = onLogout)
        },
    )
}

@Composable
private fun UserCard(user: LoggedUser) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .background(Surface, shape)
            .border(1.dp, Accent.copy(alpha = 0.5f), shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Hola, ${user.username}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                if (user.isStaff) "ADMIN" else "CLIENTE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Accent,
                modifier = Modifier
                    .border(1.dp, if (user.isStaff) Accent else Border, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        Text(user.email, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}
