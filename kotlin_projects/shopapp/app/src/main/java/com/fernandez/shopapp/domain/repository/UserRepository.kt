package com.fernandez.shopapp.domain.repository

import com.fernandez.shopapp.domain.model.ImageFile
import com.fernandez.shopapp.domain.model.NotificationResult
import com.fernandez.shopapp.domain.model.Recipient
import com.fernandez.shopapp.domain.model.User
import com.fernandez.shopapp.domain.model.UserPayload

/** Perfil propio y gestión de usuarios; la gestión solo la permite el backend a cuentas staff. */
interface UserRepository {
    suspend fun getUsers(
        search: String? = null,
        isStaff: Boolean? = null,
        isActive: Boolean? = null,
        page: Int? = null,
    ): Result<Pair<List<User>, Int>>
    suspend fun getUser(id: Int): Result<User>
    suspend fun createUser(payload: UserPayload): Result<User>
    suspend fun updateUser(id: Int, payload: UserPayload): Result<User>
    suspend fun setStaff(id: Int, staff: Boolean): Result<User>
    suspend fun deleteUser(id: Int): Result<Unit>
    /** Devuelve si el usuario quedó activo. */
    suspend fun toggleActive(id: Int): Result<Boolean>
    suspend fun getProfile(): Result<User>
    /** Reemplaza la foto propia y devuelve el perfil actualizado. */
    suspend fun uploadAvatar(image: ImageFile): Result<User>
    suspend fun sendNotification(subject: String, message: String, recipient: Recipient): Result<NotificationResult>
    suspend fun getStats(): Result<Map<String, Int>>
}
