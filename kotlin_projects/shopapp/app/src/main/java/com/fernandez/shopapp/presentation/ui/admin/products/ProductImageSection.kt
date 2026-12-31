package com.fernandez.shopapp.presentation.ui.admin.products

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.presentation.components.ProductImage
import com.fernandez.shopapp.presentation.components.rememberImagePicker
import com.fernandez.shopapp.presentation.viewmodel.FormState
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.AccentOnDark
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Success

/** Foto del producto con botón para cambiarla. Se sube al elegirla, sin esperar a "Guardar". */
@Composable
fun ProductImageSection(product: Product, upload: FormState, onImagePicked: (Uri) -> Unit) {
    val uploading = upload == FormState.Saving
    val pickImage = rememberImagePicker(onImagePicked)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth().height(200.dp).clip(MaterialTheme.shapes.large)) {
            ProductImage(product.imageUrl, product.name, Modifier.fillMaxSize())
            if (uploading) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)), Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else {
                IconButton(
                    onClick = pickImage,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).background(Accent, CircleShape),
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = "Cambiar foto del producto", tint = AccentOnDark)
                }
            }
        }
        when (upload) {
            is FormState.Error -> Text(upload.message, color = Error)
            FormState.Saved -> Text("Foto actualizada", color = Success)
            else -> Unit
        }
    }
}
