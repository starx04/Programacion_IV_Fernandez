package com.fernandez.shopapp.presentation.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.presentation.components.ShopButton
import com.fernandez.shopapp.presentation.components.ShopOutlinedButton
import com.fernandez.shopapp.presentation.components.ShopTextField
import com.fernandez.shopapp.presentation.viewmodel.FormState
import com.fernandez.shopapp.presentation.viewmodel.PasswordResetViewModel
import com.fernandez.shopapp.theme.TextPrimary

/** Paso 1: pide el correo con el código. */
@Composable
fun ForgotPasswordScreen(
    onHaveCode: () -> Unit,
    onGoToLogin: () -> Unit,
    viewModel: PasswordResetViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current
    val sending = state == FormState.Saving
    val canSend = '@' in email && !sending
    val submit = {
        focus.clearFocus()
        if (canSend) viewModel.requestReset(email)
    }

    AuthLayout(
        subtitle = "Recupera tu contraseña",
        footerQuestion = "¿Ya la recordaste?",
        footerAction = "Inicia sesión",
        onFooterClick = onGoToLogin,
        footerEnabled = !sending,
    ) {
        if (state == FormState.Saved) {
            // El backend no revela si el correo existe, así que el mensaje tampoco.
            Text(
                "Si ${email.trim()} está registrado, recibirás un correo con el enlace para cambiar tu contraseña.",
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            ShopButton("Ya tengo el enlace", onHaveCode)
        } else {
            (state as? FormState.Error)?.let { FormErrorBanner(it.message) }
            ShopTextField(
                email, { email = it; viewModel.clearError() }, "Correo de tu cuenta",
                leadingIcon = Icons.Filled.Email,
                enabled = !sending,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done,
                onImeAction = submit,
            )
            Spacer(Modifier.height(16.dp))
            ShopButton("Enviar enlace", submit, enabled = '@' in email, loading = sending)
            Spacer(Modifier.height(8.dp))
            ShopOutlinedButton("Ya tengo el enlace", onHaveCode, enabled = !sending)
        }
    }
}
