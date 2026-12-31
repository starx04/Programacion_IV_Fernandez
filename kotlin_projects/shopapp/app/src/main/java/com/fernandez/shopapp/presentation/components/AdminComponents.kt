package com.fernandez.shopapp.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.presentation.viewmodel.FormState
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.AccentOnDark
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.Border
import com.fernandez.shopapp.theme.BorderLight
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.Surface2
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary
import androidx.compose.material3.Surface as MaterialSurface

/** Estructura de los listados de administración: cabecera (con búsqueda si [search] no es null), contenido y avisos. */
@Composable
fun AdminListLayout(
    summary: String,
    message: String?,
    onMessageShown: () -> Unit,
    search: String? = null,
    onSearch: (String) -> Unit = {},
    searchLabel: String = "Buscar",
    onNew: (() -> Unit)? = null,
    filters: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    val messageShown by rememberUpdatedState(onMessageShown)
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            messageShown()
        }
    }
    Box(Modifier.fillMaxSize().background(Background)) {
        Column {
            Column(
                Modifier.fillMaxWidth().background(Surface).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(summary, color = TextSecondary, modifier = Modifier.weight(1f))
                    if (onNew != null) {
                        Button(
                            onClick = onNew,
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentOnDark),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("Agregar", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
                if (search != null) {
                    ShopTextField(search, onSearch, searchLabel, leadingIcon = Icons.Filled.Search, imeAction = ImeAction.Search)
                }
                filters()
            }
            Box(Modifier.weight(1f)) { content() }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

/** Tarjeta de un elemento de los listados de administración. */
@Composable
fun AdminCard(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    MaterialSurface(
        color = Surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, BorderLight),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** Etiqueta pequeña de color: "Inactiva", "Agotado", "Staff"... */
@Composable
fun Tag(text: String, color: Color) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = color,
        maxLines = 1,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), MaterialTheme.shapes.extraSmall)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
fun ShopSwitch(checked: Boolean, onChange: (Boolean) -> Unit, description: String, enabled: Boolean = true) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = AccentOnDark,
            checkedTrackColor = Accent,
            uncheckedThumbColor = TextSecondary,
            uncheckedTrackColor = Surface2,
            uncheckedBorderColor = Border,
        ),
        modifier = Modifier.semantics { contentDescription = description },
    )
}

/** Fila de formulario con título, explicación e interruptor. */
@Composable
fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    Row(
        Modifier.fillMaxWidth().background(Surface2, MaterialTheme.shapes.medium).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        ShopSwitch(checked, onChange, title, enabled)
    }
}

/** Formulario en hoja inferior. Mientras guarda no se puede cerrar ni enviar otra vez. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormSheet(
    title: String,
    state: FormState,
    canSave: Boolean,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val saving = state == FormState.Saving
    val currentlySaving by rememberUpdatedState(saving)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
            confirmValueChange = { it != SheetValue.Hidden || !currentlySaving },
        ),
        containerColor = Surface,
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
            content()
            if (state is FormState.Error) Text(state.message, color = Error)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShopOutlinedButton("Cancelar", onDismiss, Modifier.weight(1f), enabled = !saving)
                ShopButton("Guardar", onSave, Modifier.weight(1f), enabled = canSave, loading = saving)
            }
        }
    }
}

/** Confirmación de una acción delicada (eliminar, desactivar, cancelar). */
@Composable
fun ConfirmDialog(title: String, text: String, confirmLabel: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmLabel, color = Error, fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Volver", color = TextSecondary) } },
        containerColor = Surface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
    )
}
