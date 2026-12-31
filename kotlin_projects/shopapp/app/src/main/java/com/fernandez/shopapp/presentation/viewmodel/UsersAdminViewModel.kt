package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.model.User
import com.fernandez.shopapp.domain.model.UserPayload
import com.fernandez.shopapp.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class UserRoleFilter(val label: String, val matches: (User) -> Boolean) {
    ALL("Todos", { true }),
    CLIENTS("Clientes", { !it.isStaff }),
    STAFF("Staff", { it.isStaff }),
    ACTIVE("Activos", { it.isActive }),
    INACTIVE("Inactivos", { !it.isActive }),
}

data class UsersAdminUiState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val search: String = "",
    val roleFilter: UserRoleFilter = UserRoleFilter.ALL,
    val form: FormState = FormState.Idle,
    val message: String? = null,
) {
    val filtered: List<User>
        get() {
            val query = search.trim()
            return users.filter {
                roleFilter.matches(it) &&
                    (it.username.contains(query, ignoreCase = true) || it.email.contains(query, ignoreCase = true))
            }
        }
}

@HiltViewModel
class UsersAdminViewModel @Inject constructor(
    private val repository: UserRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(UsersAdminUiState())
    val state: StateFlow<UsersAdminUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init { load() }

    fun load() {
        loadJob?.cancel()
        _state.update { it.copy(isLoading = true, error = null) }
        loadJob = viewModelScope.launch {
            loadAllUsers()
                .onSuccess { list -> _state.update { it.copy(users = list, isLoading = false) } }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "Error al cargar usuarios") }
                }
        }
    }

    /** La búsqueda y los filtros son locales, así que se traen todas las páginas. */
    private suspend fun loadAllUsers(): Result<List<User>> {
        val all = mutableListOf<User>()
        var page = 1
        while (true) {
            val (items, total) = repository.getUsers(page = page).getOrElse { return Result.failure(it) }
            all += items
            if (items.isEmpty() || all.size >= total) return Result.success(all.distinctBy(User::id))
            page++
        }
    }

    fun setSearch(query: String) = _state.update { it.copy(search = query) }

    fun setRoleFilter(filter: UserRoleFilter) = _state.update { it.copy(roleFilter = filter) }

    /** Cambio optimista: se ve al instante y se revierte si el servidor lo rechaza. */
    fun setStaff(id: Int, staff: Boolean) {
        replace(id) { it.copy(isStaff = staff) }
        viewModelScope.launch {
            repository.setStaff(id, staff).onFailure { e ->
                replace(id) { it.copy(isStaff = !staff) }
                _state.update { it.copy(message = e.message ?: "No se pudo cambiar el rol") }
            }
        }
    }

    fun toggleActive(id: Int) {
        val before = _state.value.users.find { it.id == id }?.isActive ?: return
        replace(id) { it.copy(isActive = !before) }
        viewModelScope.launch {
            repository.toggleActive(id)
                .onSuccess { active -> replace(id) { it.copy(isActive = active) } }
                .onFailure { e ->
                    replace(id) { it.copy(isActive = before) }
                    _state.update { it.copy(message = e.message ?: "No se pudo cambiar el estado") }
                }
        }
    }

    /** Crea el usuario, o lo edita si [id] no es null. */
    fun save(id: Int?, payload: UserPayload) {
        if (_state.value.form == FormState.Saving) return
        _state.update { it.copy(form = FormState.Saving) }
        viewModelScope.launch {
            val result = if (id == null) repository.createUser(payload) else repository.updateUser(id, payload)
            result
                .onSuccess { saved ->
                    _state.update { s ->
                        s.copy(
                            users = if (id == null) listOf(saved) + s.users
                            else s.users.map { if (it.id == id) saved else it },
                            form = FormState.Saved,
                            message = if (id == null) "Usuario creado" else "Usuario actualizado",
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(form = FormState.Error(e.message ?: "No se pudo guardar")) } }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repository.deleteUser(id)
                .onSuccess {
                    _state.update { s -> s.copy(users = s.users.filter { it.id != id }, message = "Usuario eliminado") }
                }
                .onFailure { e -> _state.update { it.copy(message = e.message ?: "No se pudo eliminar") } }
        }
    }

    fun resetForm() = _state.update { it.copy(form = FormState.Idle) }

    fun messageShown() = _state.update { it.copy(message = null) }

    private fun replace(id: Int, change: (User) -> User) = _state.update { s ->
        s.copy(users = s.users.map { if (it.id == id) change(it) else it })
    }
}
