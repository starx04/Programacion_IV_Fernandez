package com.fernandez.shopapp.presentation.ui.uipublic.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.domain.model.Category
import com.fernandez.shopapp.presentation.components.ProductCard
import com.fernandez.shopapp.presentation.components.ShopButton
import com.fernandez.shopapp.presentation.components.ShopOutlinedButton
import com.fernandez.shopapp.presentation.viewmodel.CatalogViewModel
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.Surface2
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary
import androidx.compose.material3.Surface as MaterialSurface

private const val FEATURED_COUNT = 4

@Composable
fun HomeScreen(
    username: String,
    onProductClick: (Int) -> Unit,
    onCatalogClick: () -> Unit,
    viewModel: CatalogViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Background),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item { Hero(username, onCatalogClick) }

        if (state.categories.isNotEmpty()) {
            item { SectionHeader("Categorías", onCatalogClick) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.categories.take(6), key = { it.id }) { CategoryCard(it, onCatalogClick) }
                }
            }
        }

        item { SectionHeader("Novedades", onCatalogClick) }

        val error = state.error
        when {
            state.isLoading -> item {
                Box(Modifier.fillMaxWidth().height(200.dp), Alignment.Center) {
                    CircularProgressIndicator(color = Accent)
                }
            }
            error != null -> item {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(error, color = TextSecondary, textAlign = TextAlign.Center)
                    ShopOutlinedButton("Reintentar", viewModel::refresh)
                }
            }
            // Dos columnas con filas normales: no se puede anidar una grilla lazy en la LazyColumn.
            else -> items(state.products.take(FEATURED_COUNT).chunked(2)) { row ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { product ->
                        ProductCard(product, { onProductClick(product.id) }, Modifier.weight(1f))
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Hero(username: String, onCatalogClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Surface2, Background)))
            .padding(horizontal = 24.dp, vertical = 36.dp),
    ) {
        Text("Hola, $username", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
        Spacer(Modifier.height(8.dp))
        Text("Descubre lo", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Normal, color = TextPrimary)
        Text("extraordinario", style = MaterialTheme.typography.displayMedium, color = Accent)
        Spacer(Modifier.height(12.dp))
        Text(
            "Los mejores productos seleccionados para ti.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
        Spacer(Modifier.height(24.dp))
        ShopButton("Ver catálogo", onCatalogClick)
    }
}

@Composable
private fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
        TextButton(onClick = onSeeAll) { Text("Ver todos", color = Accent) }
    }
}

@Composable
private fun CategoryCard(category: Category, onClick: () -> Unit) {
    MaterialSurface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = Surface2,
        modifier = Modifier.width(132.dp),
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.Category, contentDescription = null, tint = Accent)
            Spacer(Modifier.height(8.dp))
            Text(
                category.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (category.totalProducts == 1) "1 producto" else "${category.totalProducts} productos",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }
}
