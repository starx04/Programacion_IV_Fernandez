package com.fernandez.shopapp.presentation.ui.client.profile

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.fernandez.shopapp.presentation.components.rememberImagePicker
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Border
import com.fernandez.shopapp.theme.OnAccent
import com.fernandez.shopapp.theme.Surface

/** Avatar circular; al tocarlo se elige otra foto. Sin foto muestra la inicial del usuario. */
@Composable
fun AvatarSection(username: String, avatarUrl: String?, uploading: Boolean, onImagePicked: (Uri) -> Unit) {
    val pickImage = rememberImagePicker(onImagePicked)

    Box(Modifier.size(104.dp)) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Accent)
                .clickable(enabled = !uploading, onClickLabel = "Cambiar foto de perfil", onClick = pickImage),
            contentAlignment = Alignment.Center,
        ) {
            Text(username.take(1).uppercase(), style = MaterialTheme.typography.displayLarge, color = OnAccent)
            if (avatarUrl != null) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "Foto de $username",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (uploading) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)), Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(28.dp), color = Color.White, strokeWidth = 2.dp)
                }
            }
        }
        // Fuera del recorte circular, para que no tape la foto ni la inicial.
        Icon(
            Icons.Filled.CameraAlt,
            contentDescription = null,
            tint = Accent,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(32.dp)
                .background(Surface, CircleShape)
                .border(1.dp, Border, CircleShape)
                .padding(7.dp),
        )
    }
}
