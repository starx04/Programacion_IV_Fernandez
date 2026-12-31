package com.fernandez.shopapp.data.repository

import com.fernandez.shopapp.data.remote.api.UserApi
import com.fernandez.shopapp.data.remote.dto.NotificationRequestDto
import com.fernandez.shopapp.data.remote.dto.StaffRequestDto
import com.fernandez.shopapp.data.remote.dto.toDomain
import com.fernandez.shopapp.data.remote.dto.toRequest
import com.fernandez.shopapp.data.remote.dto.toUpdateRequest
import com.fernandez.shopapp.domain.model.ImageFile
import com.fernandez.shopapp.domain.model.NotificationResult
import com.fernandez.shopapp.domain.model.Recipient
import com.fernandez.shopapp.domain.model.User
import com.fernandez.shopapp.domain.model.UserPayload
import com.fernandez.shopapp.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val api: UserApi,
) : UserRepository {

    override suspend fun getUsers(
        search: String?,
        isStaff: Boolean?,
        isActive: Boolean?,
        page: Int?,
    ): Result<Pair<List<User>, Int>> =
        apiCall { api.getUsers(search, isStaff, isActive, page) }
            .map { body -> body.results.map { it.toDomain() } to body.count }

    override suspend fun getUser(id: Int): Result<User> =
        apiCall { api.getUser(id) }.map { it.toDomain() }

    override suspend fun createUser(payload: UserPayload): Result<User> =
        apiCall { api.createUser(payload.toRequest()) }.map { it.toDomain() }

    override suspend fun updateUser(id: Int, payload: UserPayload): Result<User> =
        apiCall { api.updateUser(id, payload.toUpdateRequest()) }.map { it.toDomain() }

    override suspend fun setStaff(id: Int, staff: Boolean): Result<User> =
        apiCall { api.setStaff(id, StaffRequestDto(staff)) }.map { it.toDomain() }

    override suspend fun deleteUser(id: Int): Result<Unit> =
        apiCallUnit { api.deleteUser(id) }

    override suspend fun toggleActive(id: Int): Result<Boolean> =
        apiCall { api.toggleActive(id) }.map { it.isActive }

    override suspend fun getProfile(): Result<User> =
        apiCall { api.getProfile() }.map { it.toDomain() }

    override suspend fun uploadAvatar(image: ImageFile): Result<User> =
        apiCall { api.uploadAvatar(image.toPart("avatar")) }.map { it.toDomain() }

    override suspend fun sendNotification(
        subject: String,
        message: String,
        recipient: Recipient,
    ): Result<NotificationResult> =
        apiCall { api.sendNotification(NotificationRequestDto(subject, message, (recipient as? Recipient.One)?.userId)) }
            .map { NotificationResult(it.sent, it.failed) }

    override suspend fun getStats(): Result<Map<String, Int>> =
        apiCall { api.getStats() }.map { s ->
            mapOf("total" to s.total, "active" to s.active, "inactive" to s.inactive, "staff" to s.staff)
        }
}
