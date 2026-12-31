package com.fernandez.shopapp.presentation.ui.client.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.domain.model.LoggedUser
import com.fernandez.shopapp.presentation.components.InfoRow
import com.fernandez.shopapp.presentation.components.SectionCard
import com.fernandez.shopapp.presentation.components.ShopButton
import com.fernandez.shopapp.presentation.components.ShopOutlinedButton
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.AccentOnDark
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary

@Composable
fun ProfileScreen(user: LoggedUser, onLogout: () -> Unit, onAdminClick: () -> Unit) {
    var confirmLogout by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(Background).verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(88.dp).background(Accent, CircleShape), contentAlignment = Alignment.Center) {
            Text(user.username.take(1).uppercase(), style = MaterialTheme.typography.displayLarge, color = AccentOnDark)
        }
        Text(user.username, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(user.email, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

        SectionCard("Información de la cuenta", Modifier.padding(vertical = 12.dp)) {
            InfoRow("ID de usuario", "${user.id}")
            InfoRow("Usuario", user.username)
            InfoRow("Correo", user.email)
            InfoRow("Rol", if (user.isStaff) "Administrador" else "Cliente")
        }
        if (user.isStaff) ShopButton("Panel de administración", onAdminClick)
        ShopOutlinedButton("Cerrar sesión", onClick = { confirmLogout = true })
    }

    if (confirmLogout) {
        LogoutDialog(onConfirm = { confirmLogout = false; onLogout() }, onDismiss = { confirmLogout = false })
    }
}

@Composable
fun LogoutDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Cerrar sesión?") },
        text = { Text("Tendrás que ingresar tu usuario y contraseña para volver a entrar.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Cerrar sesión", color = Error) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) } },
        containerColor = Surface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
    )
}
