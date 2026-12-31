package com.fernandez.shopapp.presentation.ui.admin.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.domain.model.User
import com.fernandez.shopapp.domain.model.UserPayload
import com.fernandez.shopapp.presentation.components.FormSheet
import com.fernandez.shopapp.presentation.components.ShopTextField
import com.fernandez.shopapp.presentation.components.SwitchRow
import com.fernandez.shopapp.presentation.viewmodel.FormState

private val emailPattern = Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")

/**
 * Crea un usuario, o edita [initial] si no es null. ShopAPI no permite cambiar el nombre de usuario
 * ni la contraseña al editar, así que ahí no se piden. Con [isSelf] se bloquean rol y estado.
 */
@Composable
fun UserFormSheet(
    initial: User?,
    isSelf: Boolean,
    state: FormState,
    onSave: (UserPayload) -> Unit,
    onDismiss: () -> Unit,
) {
    var username by rememberSaveable { mutableStateOf(initial?.username.orEmpty()) }
    var email by rememberSaveable { mutableStateOf(initial?.email.orEmpty()) }
    var firstName by rememberSaveable { mutableStateOf(initial?.firstName.orEmpty()) }
    var lastName by rememberSaveable { mutableStateOf(initial?.lastName.orEmpty()) }
    // Sin rememberSaveable: la contraseña no debe quedar guardada en el estado de la pantalla.
    var password by remember { mutableStateOf("") }
    var staff by rememberSaveable { mutableStateOf(initial?.isStaff ?: false) }
    var active by rememberSaveable { mutableStateOf(initial?.isActive ?: true) }

    val isNew = initial == null
    val usernameOk = username.trim().length >= 3
    val emailOk = email.trim().matches(emailPattern)
    val passwordOk = !isNew || password.length >= 8
    val enabled = state != FormState.Saving

    FormSheet(
        title = if (isNew) "Nuevo usuario" else "Editar ${initial?.username}",
        state = state,
        canSave = usernameOk && emailOk && passwordOk,
        onSave = {
            onSave(
                UserPayload(
                    username.trim(), email.trim(), firstName.trim(), lastName.trim(), staff, active,
                    password = password.takeIf { isNew },
                ),
            )
        },
        onDismiss = onDismiss,
    ) {
        if (isNew) {
            ShopTextField(
                username, { username = it }, "Usuario *",
                error = if (username.isNotEmpty() && !usernameOk) "Mínimo 3 caracteres" else null,
                enabled = enabled,
            )
        }
        ShopTextField(
            email, { email = it }, "Correo *",
            error = if (email.isNotEmpty() && !emailOk) "Correo inválido" else null,
            enabled = enabled,
            keyboardType = KeyboardType.Email,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ShopTextField(firstName, { firstName = it }, "Nombre", Modifier.weight(1f), enabled = enabled)
            ShopTextField(lastName, { lastName = it }, "Apellido", Modifier.weight(1f), enabled = enabled)
        }
        if (isNew) {
            ShopTextField(
                password, { password = it }, "Contraseña *",
                isPassword = true,
                error = if (password.isNotEmpty() && !passwordOk) "Mínimo 8 caracteres" else null,
                enabled = enabled,
            )
        }
        SwitchRow("Rol staff", "Acceso al panel de administración", staff, { staff = it }, enabled && !isSelf)
        SwitchRow("Cuenta activa", "Puede iniciar sesión", active, { active = it }, enabled && !isSelf)
    }
}
