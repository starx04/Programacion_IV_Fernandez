package com.fernandez.shopapp.presentation.ui.admin.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.domain.model.MAX_SUBJECT_LENGTH
import com.fernandez.shopapp.domain.model.Recipient
import com.fernandez.shopapp.domain.model.parseRecipient
import com.fernandez.shopapp.presentation.components.ConfirmDialog
import com.fernandez.shopapp.presentation.components.ShopButton
import com.fernandez.shopapp.presentation.components.ShopTextField
import com.fernandez.shopapp.presentation.viewmodel.FormState
import com.fernandez.shopapp.presentation.viewmodel.SendNotificationViewModel
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Success
import com.fernandez.shopapp.theme.TextSecondary

/** Correo a un usuario o a todos los clientes. Siempre se confirma: un correo no se puede deshacer. */
@Composable
fun SendNotificationScreen(viewModel: SendNotificationViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var subject by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var userId by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf(false) }

    val recipient = parseRecipient(userId)
    val sending = state.form == FormState.Saving
    val subjectOk = subject.trim().length <= MAX_SUBJECT_LENGTH

    LaunchedEffect(state.form) {
        if (state.form == FormState.Saved) {
            subject = ""
            message = ""
        }
    }

    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Envía un correo a un usuario o a todos los clientes activos.", color = TextSecondary)
        ShopTextField(
            subject, { subject = it }, "Asunto *",
            error = if (!subjectOk) "Máximo $MAX_SUBJECT_LENGTH caracteres" else null,
            enabled = !sending,
        )
        ShopTextField(message, { message = it }, "Mensaje *", singleLine = false, enabled = !sending)
        ShopTextField(
            userId, { userId = it }, "ID de usuario (vacío = todos)",
            error = if (recipient == null) "ID inválido" else null,
            enabled = !sending,
            keyboardType = KeyboardType.Number,
        )
        (state.form as? FormState.Error)?.let { Text(it.message, color = Error) }
        state.result?.let {
            Text(
                "Enviado a ${it.sent} usuario(s)" + if (it.failed > 0) ", ${it.failed} fallido(s)" else "",
                color = Success,
            )
        }
        ShopButton(
            if (recipient is Recipient.One) "Enviar al usuario #${recipient.userId}" else "Enviar a todos",
            onClick = { confirm = true },
            enabled = subject.isNotBlank() && subjectOk && message.isNotBlank() && recipient != null,
            loading = sending,
        )
    }

    if (confirm && recipient != null) {
        ConfirmDialog(
            title = "¿Enviar correo?",
            text = when (recipient) {
                Recipient.Everyone -> "Lo recibirán todos los clientes activos. No se puede deshacer."
                is Recipient.One -> "Lo recibirá el usuario #${recipient.userId}. No se puede deshacer."
            },
            confirmLabel = "Enviar",
            onConfirm = { confirm = false; viewModel.send(subject, message, recipient) },
            onDismiss = { confirm = false },
        )
    }
}
