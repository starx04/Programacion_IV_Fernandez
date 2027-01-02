package com.fernandez.shopapp.presentation.ui.admin.users

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.domain.model.User
import com.fernandez.shopapp.presentation.components.AdminCard
import com.fernandez.shopapp.presentation.components.AdminListLayout
import com.fernandez.shopapp.presentation.components.ConfirmDialog
import com.fernandez.shopapp.presentation.components.ErrorScreen
import com.fernandez.shopapp.presentation.components.LoadingScreen
import com.fernandez.shopapp.presentation.components.PlaceholderScreen
import com.fernandez.shopapp.presentation.components.ShopFilterChip
import com.fernandez.shopapp.presentation.components.ShopSwitch
import com.fernandez.shopapp.presentation.components.Tag
import com.fernandez.shopapp.presentation.components.countLabel
import com.fernandez.shopapp.presentation.viewmodel.FormState
import com.fernandez.shopapp.presentation.viewmodel.UserRoleFilter
import com.fernandez.shopapp.presentation.viewmodel.UsersAdminViewModel
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.OnAccent
import com.fernandez.shopapp.theme.Surface2
import com.fernandez.shopapp.theme.TextFaint
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary

/** [currentUserId]: la cuenta que administra no puede quitarse el rol, desactivarse ni eliminarse. */
@Composable
fun UsersAdminScreen(currentUserId: Int, viewModel: UsersAdminViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showForm by rememberSaveable { mutableStateOf(false) }
    var editId by rememberSaveable { mutableStateOf<Int?>(null) }
    var staffId by rememberSaveable { mutableStateOf<Int?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<Int?>(null) }

    val closeForm = { showForm = false; viewModel.resetForm() }
    LaunchedEffect(state.form) { if (state.form == FormState.Saved) closeForm() }

    AdminListLayout(
        summary = countLabel(state.filtered.size, state.users.size, "usuario", "usuarios"),
        search = state.search,
        onSearch = viewModel::setSearch,
        searchLabel = "Buscar por usuario o correo",
        message = state.message,
        onMessageShown = viewModel::messageShown,
        onNew = { editId = null; showForm = true },
        filters = {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(UserRoleFilter.entries) { filter ->
                    ShopFilterChip(filter.label, state.roleFilter == filter) { viewModel.setRoleFilter(filter) }
                }
            }
        },
    ) {
        val error = state.error
        when {
            state.isLoading -> LoadingScreen("Cargando usuarios…")
            error != null -> ErrorScreen(error, viewModel::load)
            state.filtered.isEmpty() -> PlaceholderScreen("Sin resultados", "No hay usuarios que mostrar.")
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.filtered, key = User::id) { user ->
                    UserRow(
                        user = user,
                        isSelf = user.id == currentUserId,
                        onToggleActive = { viewModel.toggleActive(user.id) },
                        onToggleStaff = { staffId = user.id },
                        onEdit = { editId = user.id; showForm = true },
                        onDelete = { deleteId = user.id },
                    )
                }
            }
        }
    }

    if (showForm) {
        UserFormSheet(
            initial = state.users.find { it.id == editId },
            isSelf = editId == currentUserId,
            state = state.form,
            onSave = { viewModel.save(editId, it) },
            onDismiss = closeForm,
        )
    }
    state.users.find { it.id == staffId }?.let { user ->
        ConfirmDialog(
            title = if (user.isStaff) "¿Quitar rol staff?" else "¿Dar rol staff?",
            text = if (user.isStaff) "${user.username} ya no podrá entrar al panel de administración."
            else "${user.username} podrá administrar productos, pedidos y usuarios.",
            confirmLabel = if (user.isStaff) "Quitar rol" else "Dar rol",
            onConfirm = { viewModel.setStaff(user.id, !user.isStaff); staffId = null },
            onDismiss = { staffId = null },
        )
    }
    state.users.find { it.id == deleteId }?.let { user ->
        ConfirmDialog(
            title = "¿Eliminar usuario?",
            text = "${user.username} se eliminará de forma permanente. Esta acción no se puede deshacer.",
            confirmLabel = "Eliminar",
            onConfirm = { viewModel.delete(user.id); deleteId = null },
            onDismiss = { deleteId = null },
        )
    }
}

@Composable
private fun UserRow(
    user: User,
    isSelf: Boolean,
    onToggleActive: () -> Unit,
    onToggleStaff: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    AdminCard {
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).background(if (user.isStaff) Accent else Surface2, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        user.username.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = if (user.isStaff) OnAccent else TextSecondary,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        user.username,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        user.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ShopSwitch(user.isActive, { onToggleActive() }, "Activar ${user.username}", enabled = !isSelf)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (user.numOrders == 1) "1 pedido" else "${user.numOrders} pedidos",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                if (isSelf) Tag("Tú", Accent) else if (user.isStaff) Tag("Staff", Accent)
                if (!user.isActive) Tag("Inactivo", Error)
                Spacer(Modifier.weight(1f))
                UserAction(
                    Icons.Filled.AdminPanelSettings, "Cambiar rol de ${user.username}",
                    if (user.isStaff) Accent else TextSecondary, !isSelf, onToggleStaff,
                )
                UserAction(Icons.Filled.Edit, "Editar ${user.username}", TextSecondary, true, onEdit)
                UserAction(Icons.Filled.Delete, "Eliminar ${user.username}", Error, !isSelf, onDelete)
            }
        }
    }
}

@Composable
private fun UserAction(icon: ImageVector, description: String, color: Color, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(40.dp), enabled = enabled) {
        Icon(
            icon,
            contentDescription = description,
            tint = if (enabled) color else TextFaint,
            modifier = Modifier.size(20.dp),
        )
    }
}
