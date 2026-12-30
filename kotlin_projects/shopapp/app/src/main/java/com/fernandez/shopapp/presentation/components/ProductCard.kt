package com.fernandez.shopapp.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.BorderLight
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.Surface2
import com.fernandez.shopapp.theme.TextFaint
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary
import androidx.compose.material3.Surface as MaterialSurface

/** Tarjeta de producto usada en el Home y en el catálogo. */
@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MaterialSurface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = Surface,
        border = BorderStroke(1.dp, BorderLight),
        modifier = modifier,
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(140.dp)) {
                ProductImage(product.imageUrl, product.name, Modifier.fillMaxSize())
                if (!product.inStock) {
                    Text(
                        "Sin stock",
                        color = MaterialTheme.colorScheme.onError,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(Error, MaterialTheme.shapes.extraSmall)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Column(Modifier.padding(12.dp)) {
                Text(
                    product.categoryName ?: "Sin categoría",
                    style = MaterialTheme.typography.labelSmall,
                    color = Accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    // Siempre dos líneas: las tarjetas de una fila quedan del mismo alto.
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    formatPrice(product.price),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Accent,
                )
                Text(
                    "${formatPrice(product.priceWithTax)} con IVA",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}

/** Imagen remota; si el producto no tiene o falla la descarga, queda el ícono de fondo. */
@Composable
fun ProductImage(url: String?, description: String, modifier: Modifier = Modifier) {
    Box(modifier.background(Surface2), contentAlignment = Alignment.Center) {
        Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = TextFaint, modifier = Modifier.size(40.dp))
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = description,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
