package com.ute.movilstore.ui.registro

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ute.movilstore.ui.multimedia.PantallaCamara
import com.ute.movilstore.ui.multimedia.VisorImagen
import com.ute.movilstore.utils.PermisosHelper
import com.ute.movilstore.utils.ValidadorImei

/** Qué foto se está tomando en este momento. */
private enum class TipoFoto(val titulo: String) {
    ETIQUETA_IMEI("Etiqueta / caja con IMEI"),
    FRONTAL("Equipo: frontal (pantalla)"),
    TRASERA("Equipo: trasera (carcasa)")
}

/**
 * Registro de un equipo para la venta:
 * 1. Foto de la etiqueta o caja donde aparece el IMEI (*#06# en el equipo).
 * 2. Digitación del IMEI con validación Luhn.
 * 3. Fotos frontal y trasera para documentar la condición del equipo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistroEquipo() {
    val context = LocalContext.current

    var imei        by remember { mutableStateOf("") }
    var modelo      by remember { mutableStateOf("") }
    var fotos       by remember { mutableStateOf<Map<TipoFoto, Uri>>(emptyMap()) }
    var fotoActual  by remember { mutableStateOf<TipoFoto?>(null) }
    var registrado  by remember { mutableStateOf(false) }

    var permisoCamara by remember {
        mutableStateOf(PermisosHelper.tienePermiso(context, android.Manifest.permission.CAMERA))
    }
    var fotoPendiente by remember { mutableStateOf<TipoFoto?>(null) }
    val launcherPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoCamara = concedido
        if (concedido) fotoActual = fotoPendiente
    }

    fun abrirCamara(tipo: TipoFoto) {
        if (permisoCamara) fotoActual = tipo
        else {
            fotoPendiente = tipo
            launcherPermiso.launch(android.Manifest.permission.CAMERA)
        }
    }

    // La cámara ocupa toda la pantalla mientras se toma la foto
    fotoActual?.let { tipo ->
        PantallaCamara(
            onFotoTomada = { uri ->
                fotos = fotos + (tipo to uri)
                fotoActual = null
            },
            onCerrar = { fotoActual = null }
        )
        return
    }

    val errorImei   = ValidadorImei.mensaje(imei)
    val imeiValido  = ValidadorImei.esValido(imei)
    val puedeGuardar = imeiValido && modelo.isNotBlank() && TipoFoto.entries.all { it in fotos }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Registrar equipo para venta", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = modelo,
                onValueChange = { modelo = it; registrado = false },
                label = { Text("Marca y modelo (ej. Samsung Galaxy A55)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = imei,
                onValueChange = { imei = ValidadorImei.limpiar(it); registrado = false },
                label = { Text("IMEI (marca *#06# en el equipo)") },
                leadingIcon = { Icon(Icons.Default.QrCodeScanner, null) },
                trailingIcon = {
                    if (imeiValido) Icon(Icons.Default.CheckCircle, "IMEI válido",
                        tint = MaterialTheme.colorScheme.primary)
                },
                isError = errorImei != null,
                supportingText = { Text(errorImei ?: "${imei.length}/15 dígitos") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            TipoFoto.entries.forEach { tipo ->
                TarjetaFoto(
                    titulo = tipo.titulo,
                    uri = fotos[tipo],
                    onTomar = { abrirCamara(tipo) }
                )
            }

            Button(
                onClick = { registrado = true },
                enabled = puedeGuardar,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Agregar al inventario") }

            if (registrado) {
                Text(
                    "Equipo $modelo (IMEI $imei) listo para publicarse en el catálogo",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun TarjetaFoto(titulo: String, uri: Uri?, onTomar: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row {
                Text(titulo, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                if (uri != null) Icon(Icons.Default.CheckCircle, null,
                    tint = MaterialTheme.colorScheme.primary)
            }
            if (uri != null) {
                Spacer(Modifier.height(8.dp))
                VisorImagen(
                    uri = uri,
                    modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp))
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onTomar) {
                Icon(Icons.Default.CameraAlt, null)
                Spacer(Modifier.width(4.dp))
                Text(if (uri == null) "Tomar foto" else "Repetir foto")
            }
        }
    }
}
