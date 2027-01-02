package com.fernandez.shopapp.presentation.ui.client.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.R
import com.fernandez.shopapp.domain.model.LoggedUser
import com.fernandez.shopapp.presentation.components.InfoRow
import com.fernandez.shopapp.presentation.components.SectionCard
import com.fernandez.shopapp.presentation.components.ShopButton
import com.fernandez.shopapp.presentation.components.ShopOutlinedButton
import com.fernandez.shopapp.presentation.viewmodel.FormState
import com.fernandez.shopapp.presentation.viewmodel.ProfileViewModel
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Success
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary

@Composable
fun ProfileScreen(
    user: LoggedUser,
    onLogout: () -> Unit,
    onAdminClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val profile = state.profile
    var confirmLogout by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(Background).verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AvatarSection(user.username, profile?.avatarUrl, state.upload == FormState.Saving, viewModel::uploadAvatar)
        when (val upload = state.upload) {
            is FormState.Error -> Text(upload.message, color = Error)
            FormState.Saved -> Text("Foto actualizada", color = Success)
            else -> Unit
        }
        Text(user.username, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(user.email, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

        SectionCard("Información de la cuenta", Modifier.padding(vertical = 12.dp)) {
            InfoRow("ID de usuario", "${user.id}")
            InfoRow("Autor de la app", stringResource(R.string.student_name))
            InfoRow("Usuario", user.username)
            val fullName = listOfNotNull(profile?.firstName, profile?.lastName).joinToString(" ").trim()
            if (fullName.isNotEmpty()) InfoRow("Nombre", fullName)
            InfoRow("Correo", user.email)
            InfoRow("Rol", if (user.isStaff) "Administrador" else "Cliente")
            if (profile != null) InfoRow("Pedidos", "${profile.numOrders}")
            state.error?.let {
                Text(it, color = Error)
                ShopOutlinedButton("Reintentar", viewModel::load)
            }
        }
        if (user.isStaff) {
            ShopButton("Panel de administración", onAdminClick)
            ShopOutlinedButton("Enviar notificación", onNotificationsClick)
        }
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
