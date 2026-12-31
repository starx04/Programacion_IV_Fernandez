package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.model.Category
import com.fernandez.shopapp.domain.model.CategoryPayload
import com.fernandez.shopapp.domain.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoriesAdminUiState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val search: String = "",
    val form: FormState = FormState.Idle,
    /** Aviso breve (snackbar) tras una acción. */
    val message: String? = null,
) {
    /** Son pocas categorías: la búsqueda se hace en el celular, sin consultar al backend. */
    val filtered: List<Category>
        get() = categories.filter { it.name.contains(search.trim(), ignoreCase = true) }
}

@HiltViewModel
class CategoriesAdminViewModel @Inject constructor(
    private val repository: CategoryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CategoriesAdminUiState())
    val state: StateFlow<CategoriesAdminUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            repository.getCategories()
                .onSuccess { list -> _state.update { it.copy(categories = list, isLoading = false) } }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "Error al cargar categorías") }
                }
        }
    }

    fun setSearch(query: String) = _state.update { it.copy(search = query) }

    /** Cambio optimista: se ve al instante y se revierte si el servidor lo rechaza. */
    fun setActive(id: Int, active: Boolean) {
        replace(id) { it.copy(isActive = active) }
        viewModelScope.launch {
            repository.setActive(id, active).onFailure { e ->
                replace(id) { it.copy(isActive = !active) }
                _state.update { it.copy(message = e.message ?: "No se pudo cambiar el estado") }
            }
        }
    }

    /** Crea la categoría, o la edita si [id] no es null. */
    fun save(id: Int?, payload: CategoryPayload) {
        if (_state.value.form == FormState.Saving) return
        _state.update { it.copy(form = FormState.Saving) }
        viewModelScope.launch {
            val result = if (id == null) repository.createCategory(payload) else repository.updateCategory(id, payload)
            result
                .onSuccess { saved ->
                    _state.update { s ->
                        s.copy(
                            categories = if (id == null) listOf(saved) + s.categories
                            else s.categories.map { if (it.id == id) saved else it },
                            form = FormState.Saved,
                            message = if (id == null) "Categoría creada" else "Categoría actualizada",
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(form = FormState.Error(e.message ?: "No se pudo guardar")) } }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repository.deleteCategory(id)
                .onSuccess {
                    _state.update { s ->
                        s.copy(categories = s.categories.filter { it.id != id }, message = "Categoría eliminada")
                    }
                }
                .onFailure { e -> _state.update { it.copy(message = e.message ?: "No se pudo eliminar") } }
        }
    }

    fun resetForm() = _state.update { it.copy(form = FormState.Idle) }

    fun messageShown() = _state.update { it.copy(message = null) }

    private fun replace(id: Int, change: (Category) -> Category) = _state.update { s ->
        s.copy(categories = s.categories.map { if (it.id == id) change(it) else it })
    }
}
