package com.fernandez.shopapp.presentation.ui.admin.categories

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.fernandez.shopapp.domain.model.Category
import com.fernandez.shopapp.domain.model.CategoryPayload
import com.fernandez.shopapp.domain.model.isValidSlug
import com.fernandez.shopapp.domain.model.toSlug
import com.fernandez.shopapp.presentation.components.FormSheet
import com.fernandez.shopapp.presentation.components.ShopTextField
import com.fernandez.shopapp.presentation.components.SwitchRow
import com.fernandez.shopapp.presentation.viewmodel.FormState

/** Crea una categoría, o edita [initial] si no es null. */
@Composable
fun CategoryFormSheet(
    initial: Category?,
    state: FormState,
    onSave: (CategoryPayload) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    // null = el usuario no ha escrito un slug propio y se genera a partir del nombre.
    var customSlug by rememberSaveable { mutableStateOf(initial?.slug) }
    var description by rememberSaveable { mutableStateOf(initial?.description.orEmpty()) }
    var active by rememberSaveable { mutableStateOf(initial?.isActive ?: true) }

    val slug = customSlug ?: name.toSlug()
    val nameOk = name.trim().length >= 2
    val enabled = state != FormState.Saving

    FormSheet(
        title = if (initial == null) "Nueva categoría" else "Editar categoría",
        state = state,
        canSave = nameOk && isValidSlug(slug),
        onSave = { onSave(CategoryPayload(name.trim(), slug, description.trim(), active)) },
        onDismiss = onDismiss,
    ) {
        ShopTextField(
            name, { name = it }, "Nombre *",
            error = if (name.isNotEmpty() && !nameOk) "Mínimo 2 caracteres" else null,
            enabled = enabled,
        )
        ShopTextField(
            slug, { customSlug = it }, "Slug (dirección) *",
            error = if (slug.isNotEmpty() && !isValidSlug(slug)) "Solo minúsculas, números y guiones" else null,
            enabled = enabled,
        )
        ShopTextField(description, { description = it }, "Descripción", singleLine = false, enabled = enabled)
        SwitchRow("Categoría activa", "Visible en el catálogo", active, { active = it }, enabled)
    }
}
