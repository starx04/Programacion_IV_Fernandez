package com.fernandez.shopapp.presentation.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.presentation.components.ShopButton
import com.fernandez.shopapp.presentation.components.ShopTextField
import com.fernandez.shopapp.presentation.viewmodel.AuthUiState
import com.fernandez.shopapp.theme.ShopAppTheme

/**
 * Pantalla sin estado: recibe el [uiState] y avisa con callbacks.
 * Así se puede previsualizar sin ViewModel ni backend.
 */
@Composable
fun LoginScreen(
    uiState: AuthUiState,
    onLogin: (username: String, password: String) -> Unit,
    onGoToRegister: () -> Unit,
    onFieldChanged: () -> Unit,
) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current

    val loading = uiState is AuthUiState.Loading
    val error = uiState as? AuthUiState.Error
    val submit = {
        focus.clearFocus()
        onLogin(username, password)
    }

    AuthLayout(
        subtitle = "Inicia sesión en tu cuenta",
        footerQuestion = "¿No tienes cuenta?",
        footerAction = "Regístrate",
        onFooterClick = onGoToRegister,
        footerEnabled = !loading,
    ) {
        // Banner solo para errores generales; los de campo van bajo cada campo.
        if (error != null && error.fieldErrors.isEmpty()) FormErrorBanner(error.message)

        ShopTextField(
            value = username,
            onValueChange = { username = it; onFieldChanged() },
            label = "Usuario",
            leadingIcon = Icons.Filled.Person,
            error = error?.fieldErrors?.get("username"),
            enabled = !loading,
        )
        ShopTextField(
            value = password,
            onValueChange = { password = it; onFieldChanged() },
            label = "Contraseña",
            leadingIcon = Icons.Filled.Lock,
            isPassword = true,
            error = error?.fieldErrors?.get("password"),
            enabled = !loading,
            imeAction = ImeAction.Done,
            onImeAction = submit,
        )
        Spacer(Modifier.height(16.dp))
        ShopButton("Iniciar sesión", onClick = submit, loading = loading)
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    ShopAppTheme {
        LoginScreen(
            uiState = AuthUiState.Error("Usuario o contraseña incorrectos"),
            onLogin = { _, _ -> },
            onGoToRegister = {},
            onFieldChanged = {},
        )
    }
}
