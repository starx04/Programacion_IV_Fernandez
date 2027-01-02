package com.fernandez.shopapp.presentation.ui.admin.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.domain.model.Category
import com.fernandez.shopapp.presentation.components.AdminCard
import com.fernandez.shopapp.presentation.components.AdminListLayout
import com.fernandez.shopapp.presentation.components.ConfirmDialog
import com.fernandez.shopapp.presentation.components.ErrorScreen
import com.fernandez.shopapp.presentation.components.LoadingScreen
import com.fernandez.shopapp.presentation.components.PlaceholderScreen
import com.fernandez.shopapp.presentation.components.ShopSwitch
import com.fernandez.shopapp.presentation.components.Tag
import com.fernandez.shopapp.presentation.components.countLabel
import com.fernandez.shopapp.presentation.viewmodel.CategoriesAdminViewModel
import com.fernandez.shopapp.presentation.viewmodel.FormState
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary

@Composable
fun CategoriesAdminScreen(viewModel: CategoriesAdminViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showForm by rememberSaveable { mutableStateOf(false) }
    var editId by rememberSaveable { mutableStateOf<Int?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<Int?>(null) }

    val closeForm = { showForm = false; viewModel.resetForm() }
    LaunchedEffect(state.form) { if (state.form == FormState.Saved) closeForm() }

    AdminListLayout(
        summary = countLabel(state.filtered.size, state.categories.size, "categoría", "categorías"),
        search = state.search,
        onSearch = viewModel::setSearch,
        searchLabel = "Buscar categoría",
        message = state.message,
        onMessageShown = viewModel::messageShown,
        onNew = { editId = null; showForm = true },
    ) {
        val error = state.error
        when {
            state.isLoading -> LoadingScreen("Cargando categorías…")
            error != null -> ErrorScreen(error, viewModel::load)
            state.filtered.isEmpty() -> PlaceholderScreen("Sin resultados", "No hay categorías que mostrar.")
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.filtered, key = Category::id) { category ->
                    CategoryRow(
                        category = category,
                        onActiveChange = { viewModel.setActive(category.id, it) },
                        onEdit = { editId = category.id; showForm = true },
                        onDelete = { deleteId = category.id },
                    )
                }
            }
        }
    }

    if (showForm) {
        CategoryFormSheet(
            initial = state.categories.find { it.id == editId },
            state = state.form,
            onSave = { viewModel.save(editId, it) },
            onDismiss = closeForm,
        )
    }
    state.categories.find { it.id == deleteId }?.let { category ->
        // Con productos no se elimina: se desactiva, para no dejarlos sin categoría.
        val hasProducts = category.totalProducts > 0
        ConfirmDialog(
            title = if (hasProducts) "¿Desactivar categoría?" else "¿Eliminar categoría?",
            text = if (hasProducts) "${category.name} tiene ${category.totalProducts} productos. Se ocultará del catálogo en lugar de eliminarse."
            else "${category.name} se eliminará de forma permanente.",
            confirmLabel = if (hasProducts) "Desactivar" else "Eliminar",
            onConfirm = {
                if (hasProducts) viewModel.setActive(category.id, false) else viewModel.delete(category.id)
                deleteId = null
            },
            onDismiss = { deleteId = null },
        )
    }
}

@Composable
private fun CategoryRow(
    category: Category,
    onActiveChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    AdminCard {
        ShopSwitch(category.isActive, onActiveChange, "Activar ${category.name}")
        Column(Modifier.weight(1f)) {
            Text(
                category.name,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text("/${category.slug}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(countLabel(category.totalProducts, one = "producto", many = "productos"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                if (!category.isActive) Tag("Inactiva", Error)
            }
        }
        Row {
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar ${category.name}", tint = TextSecondary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar ${category.name}", tint = Error)
            }
        }
    }
}
