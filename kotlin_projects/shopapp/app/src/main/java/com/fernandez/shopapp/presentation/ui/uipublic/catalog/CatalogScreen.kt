package com.fernandez.shopapp.presentation.ui.uipublic.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.presentation.components.ErrorScreen
import com.fernandez.shopapp.presentation.components.LoadingScreen
import com.fernandez.shopapp.presentation.components.ProductCard
import com.fernandez.shopapp.presentation.components.ShopTextField
import com.fernandez.shopapp.presentation.viewmodel.CatalogUiState
import com.fernandez.shopapp.presentation.viewmodel.CatalogViewModel
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.AccentOnDark
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.Surface2
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary

private val orderingOptions = listOf(
    "" to "Relevancia",
    "price" to "Precio ↑",
    "-price" to "Precio ↓",
    "-created_at" to "Recientes",
)

@Composable
fun CatalogScreen(
    onProductClick: (Int) -> Unit,
    viewModel: CatalogViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(Background)) {
        CatalogFilters(state, viewModel::setSearch, viewModel::setOrdering, viewModel::setCategory)

        val error = state.error
        when {
            state.isLoading -> LoadingScreen()
            // Si ya hay productos, un fallo al cargar más no borra lo que se estaba viendo.
            error != null && state.products.isEmpty() -> ErrorScreen(error, viewModel::refresh)
            state.products.isEmpty() -> EmptyResults()
            else -> ProductGrid(state, onProductClick, viewModel::loadMore)
        }
    }
}

@Composable
private fun CatalogFilters(
    state: CatalogUiState,
    onSearch: (String) -> Unit,
    onOrdering: (String) -> Unit,
    onCategory: (Int?) -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(Surface).padding(vertical = 12.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Catálogo", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(
                if (state.total == 1) "1 producto" else "${state.total} productos",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        ShopTextField(
            value = state.search,
            onValueChange = onSearch,
            label = "Buscar productos",
            leadingIcon = Icons.Filled.Search,
            imeAction = ImeAction.Search,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(orderingOptions) { (value, label) ->
                CatalogChip(label, selected = state.ordering == value) { onOrdering(value) }
            }
        }
        if (state.categories.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item { CatalogChip("Todas", selected = state.selectedCategory == null) { onCategory(null) } }
                items(state.categories, key = { it.id }) { category ->
                    CatalogChip(category.name, selected = state.selectedCategory == category.id) {
                        onCategory(category.id)
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Accent,
            selectedLabelColor = AccentOnDark,
            containerColor = Surface2,
            labelColor = TextSecondary,
        ),
    )
}

@Composable
private fun ProductGrid(
    state: CatalogUiState,
    onProductClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    val nearEnd by remember {
        derivedStateOf {
            val info = gridState.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 3
        }
    }
    // La cantidad de productos es clave: si tras cargar una página se sigue al final, pide otra.
    LaunchedEffect(nearEnd, state.products.size) {
        if (nearEnd && state.hasMore) onLoadMore()
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(state.products, key = Product::id) { product ->
            ProductCard(product, onClick = { onProductClick(product.id) })
        }
        if (state.isLoadingMore) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(28.dp), color = Accent, strokeWidth = 2.dp)
                }
            }
        }
    }
}

@Composable
private fun EmptyResults() {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Sin resultados", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        Text("Prueba con otra búsqueda o categoría.", color = TextSecondary)
    }
}
