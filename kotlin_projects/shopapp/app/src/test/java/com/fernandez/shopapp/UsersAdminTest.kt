package com.fernandez.shopapp

import com.fernandez.shopapp.data.remote.dto.toUpdateRequest
import com.fernandez.shopapp.domain.model.User
import com.fernandez.shopapp.domain.model.UserPayload
import com.fernandez.shopapp.presentation.viewmodel.UserRoleFilter
import com.fernandez.shopapp.presentation.viewmodel.UsersAdminUiState
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class UsersAdminTest {

    private fun user(id: Int, name: String, staff: Boolean, active: Boolean) =
        User(id, name, "$name@correo.test", "", "", staff, active, "", 0)

    @Test
    fun filtered_buscaPorUsuarioOCorreoYCombinaElRol() {
        val state = UsersAdminUiState(
            users = listOf(user(1, "ana", true, true), user(2, "beto", false, true), user(3, "carla", false, false)),
        )
        fun ids(search: String, filter: UserRoleFilter) =
            state.copy(search = search, roleFilter = filter).filtered.map { it.id }
        assertEquals(listOf(1), ids(" ANA ", UserRoleFilter.ALL))
        assertEquals(listOf(2), ids("beto@", UserRoleFilter.CLIENTS))
        assertEquals(listOf(2, 3), ids("", UserRoleFilter.CLIENTS))
        assertEquals(listOf(3), ids("", UserRoleFilter.INACTIVE))
    }

    @Test
    fun alEditar_noSeEnvianUsuarioNiContrasena() {
        val payload = UserPayload("ana", "ana@correo.test", "Ana", "Paz", false, true, password = "no-enviar")
        val json = Gson().toJson(payload.toUpdateRequest())
        assertFalse(json, json.contains("username") || json.contains("password") || json.contains("no-enviar"))
    }
}
