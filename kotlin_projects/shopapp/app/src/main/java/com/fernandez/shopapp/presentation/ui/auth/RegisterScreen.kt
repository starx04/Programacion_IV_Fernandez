package com.fernandez.shopapp.presentation.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.presentation.components.ShopButton
import com.fernandez.shopapp.presentation.components.ShopTextField
import com.fernandez.shopapp.presentation.viewmodel.AuthUiState
import com.fernandez.shopapp.theme.ShopAppTheme

@Composable
fun RegisterScreen(
    uiState: AuthUiState,
    onRegister: (username: String, email: String, password: String, password2: String) -> Unit,
    onGoToLogin: () -> Unit,
    onFieldChanged: () -> Unit,
) {
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var password2 by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current

    val loading = uiState is AuthUiState.Loading
    val error = uiState as? AuthUiState.Error
    val fieldError = { key: String -> error?.fieldErrors?.get(key) }
    val submit = {
        focus.clearFocus()
        onRegister(username, email, password, password2)
    }

    AuthLayout(
        subtitle = "Crea tu cuenta gratis",
        footerQuestion = "¿Ya tienes cuenta?",
        footerAction = "Inicia sesión",
        onFooterClick = onGoToLogin,
        footerEnabled = !loading,
    ) {
        if (error != null) FormErrorBanner(error.message)

        ShopTextField(
            value = username,
            onValueChange = { username = it; onFieldChanged() },
            label = "Usuario",
            leadingIcon = Icons.Filled.Person,
            error = fieldError("username"),
            enabled = !loading,
        )
        ShopTextField(
            value = email,
            onValueChange = { email = it; onFieldChanged() },
            label = "Correo electrónico",
            leadingIcon = Icons.Filled.Email,
            keyboardType = KeyboardType.Email,
            error = fieldError("email"),
            enabled = !loading,
        )
        ShopTextField(
            value = password,
            onValueChange = { password = it; onFieldChanged() },
            label = "Contraseña",
            leadingIcon = Icons.Filled.Lock,
            isPassword = true,
            error = fieldError("password"),
            enabled = !loading,
        )
        ShopTextField(
            value = password2,
            onValueChange = { password2 = it; onFieldChanged() },
            label = "Confirmar contraseña",
            leadingIcon = Icons.Filled.LockReset,
            isPassword = true,
            error = fieldError("password2"),
            enabled = !loading,
            imeAction = ImeAction.Done,
            onImeAction = submit,
        )
        Spacer(Modifier.height(16.dp))
        ShopButton("Crear mi cuenta", onClick = submit, loading = loading)
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    ShopAppTheme {
        RegisterScreen(
            uiState = AuthUiState.Error(
                "Revisa los campos marcados",
                mapOf("password2" to "Las contraseñas no coinciden"),
            ),
            onRegister = { _, _, _, _ -> },
            onGoToLogin = {},
            onFieldChanged = {},
        )
    }
}
