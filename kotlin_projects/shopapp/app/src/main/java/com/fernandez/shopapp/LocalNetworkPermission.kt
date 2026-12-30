package com.fernandez.shopapp

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Desde Android 17 (API 37) las apps necesitan ACCESS_LOCAL_NETWORK para conectarse a IPs
 * privadas (10.0.2.2 en el emulador, 192.168.x.x en la red del laboratorio). Sin él, las
 * peticiones al backend de desarrollo terminan en timeout.
 *
 * Pide el permiso una vez y luego muestra [content]. No hace nada en versiones anteriores ni
 * cuando la app usa el backend desplegado.
 * Si el usuario lo rechaza, igual se muestra el contenido: la pantalla mostrará el error de red.
 */
@Composable
fun LocalNetworkPermissionGate(content: @Composable () -> Unit) {
    if (Build.VERSION.SDK_INT < LOCAL_NETWORK_MIN_SDK || !isLocalBackend(BuildConfig.API_BASE_URL)) {
        content()
        return
    }
    val context = LocalContext.current
    var resolved by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, LOCAL_NETWORK_PERMISSION) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        resolved = true
    }
    LaunchedEffect(Unit) {
        if (!resolved) launcher.launch(LOCAL_NETWORK_PERMISSION)
    }
    if (resolved) content()
}

/** true si la URL apunta a una IP privada (emulador o red del laboratorio). */
internal fun isLocalBackend(apiBaseUrl: String): Boolean {
    val host = apiBaseUrl.substringAfter("://").substringBefore("/").substringBefore(":")
    return host.startsWith("10.") || host.startsWith("192.168.") ||
        Regex("""172\.(1[6-9]|2\d|3[01])\..*""").matches(host)
}

private const val LOCAL_NETWORK_MIN_SDK = 37
private const val LOCAL_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"
