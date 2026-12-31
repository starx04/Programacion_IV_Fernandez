package com.fernandez.shopapp.presentation.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.domain.model.parseResetLink
import com.fernandez.shopapp.presentation.components.ShopButton
import com.fernandez.shopapp.presentation.components.ShopTextField
import com.fernandez.shopapp.presentation.viewmodel.FormState
import com.fernandez.shopapp.presentation.viewmodel.PasswordResetViewModel

/** Paso 2: uid y token del correo más la contraseña nueva. Se puede pegar el enlace completo. */
@Composable
fun ResetPasswordScreen(
    onPasswordChanged: () -> Unit,
    onGoToLogin: () -> Unit,
    viewModel: PasswordResetViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var uid by rememberSaveable { mutableStateOf("") }
    var token by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var password2 by remember { mutableStateOf("") }
    val focus = LocalFocusManager.current

    val currentOnChanged by rememberUpdatedState(onPasswordChanged)
    LaunchedEffect(state) { if (state == FormState.Saved) currentOnChanged() }

    val enabled = state != FormState.Saving
    val valid = uid.isNotBlank() && token.isNotBlank() && password.length >= 8 && password == password2
    val submit = {
        focus.clearFocus()
        if (valid) viewModel.confirmReset(uid, token, password, password2)
    }
    // En cualquiera de los dos campos se puede pegar el enlace entero.
    val onCodeChange: (String, (String) -> Unit) -> Unit = { text, setField ->
        viewModel.clearError()
        val code = parseResetLink(text)
        if (code != null) {
            uid = code.uid
            token = code.token
        } else {
            setField(text)
        }
    }

    AuthLayout(
        subtitle = "Crea una contraseña nueva",
        footerQuestion = "¿Ya la recordaste?",
        footerAction = "Inicia sesión",
        onFooterClick = onGoToLogin,
        footerEnabled = enabled,
    ) {
        (state as? FormState.Error)?.let { FormErrorBanner(it.message) }
        ShopTextField(
            uid, { onCodeChange(it) { value -> uid = value } }, "Enlace del correo o uid",
            leadingIcon = Icons.Filled.Person,
            enabled = enabled,
        )
        ShopTextField(
            token, { onCodeChange(it) { value -> token = value } }, "Token",
            leadingIcon = Icons.Filled.Key,
            enabled = enabled,
        )
        ShopTextField(
            password, { password = it; viewModel.clearError() }, "Contraseña nueva",
            leadingIcon = Icons.Filled.Lock,
            isPassword = true,
            error = if (password.isNotEmpty() && password.length < 8) "Mínimo 8 caracteres" else null,
            enabled = enabled,
        )
        ShopTextField(
            password2, { password2 = it; viewModel.clearError() }, "Repite la contraseña",
            leadingIcon = Icons.Filled.LockReset,
            isPassword = true,
            error = if (password2.isNotEmpty() && password != password2) "Las contraseñas no coinciden" else null,
            enabled = enabled,
            imeAction = ImeAction.Done,
            onImeAction = submit,
        )
        Spacer(Modifier.height(16.dp))
        ShopButton("Cambiar contraseña", submit, enabled = valid, loading = !enabled)
    }
}
