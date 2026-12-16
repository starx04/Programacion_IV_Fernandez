package com.ute.movilstore.ui.permisos

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.ute.movilstore.utils.PermisosHelper

@Composable
fun VerificarPermisoCamara_mp(
    contenidoConPermiso: @Composable () -> Unit,
    contenidoSinPermiso: @Composable (onSolicitar: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var permisoConcedido by remember {
        mutableStateOf(
            PermisosHelper.tienePermiso(context, android.Manifest.permission.CAMERA)
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { permisoConcedido = it }

    if (permisoConcedido) {
        contenidoConPermiso()
    } else {
        contenidoSinPermiso {
            launcher.launch(android.Manifest.permission.CAMERA)
        }
    }
}