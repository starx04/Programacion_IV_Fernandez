package com.fernandez.shopapp.data.remote.dto

import com.fernandez.shopapp.data.remote.resolveMediaUrl
import com.fernandez.shopapp.domain.model.User
import com.fernandez.shopapp.domain.model.UserPayload
import com.google.gson.annotations.SerializedName

data class UserDto(
    val id: Int,
    val username: String,
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("is_staff") val isStaff: Boolean,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("date_joined") val dateJoined: String,
    @SerializedName("num_orders") val numOrders: Int,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
)

data class UserRequestDto(
    val username: String,
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("is_staff") val isStaff: Boolean,
    @SerializedName("is_active") val isActive: Boolean,
    val password: String? = null,
)

/** ShopAPI no permite cambiar el usuario ni la contraseña al editar. */
data class UserUpdateRequestDto(
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("is_staff") val isStaff: Boolean,
    @SerializedName("is_active") val isActive: Boolean,
)

/** PATCH parcial: cambia solo el rol. */
data class StaffRequestDto(@SerializedName("is_staff") val isStaff: Boolean)

/** Sin [userId] el correo se envía a todos los clientes activos. */
data class NotificationRequestDto(
    val subject: String,
    val message: String,
    @SerializedName("user_id") val userId: Int?,
)

data class NotificationResultDto(val sent: Int, val failed: Int)

data class ToggleActiveResponseDto(
    val message: String,
    @SerializedName("is_active") val isActive: Boolean,
)

data class UserStatsDto(
    val total: Int,
    val active: Int,
    val inactive: Int,
    val staff: Int,
)

// ── Mappers ────────────────────────────────────────────────────
fun UserDto.toDomain() = User(
    id = id,
    username = username,
    email = email,
    firstName = firstName,
    lastName = lastName,
    isStaff = isStaff,
    isActive = isActive,
    dateJoined = dateJoined,
    numOrders = numOrders,
    avatarUrl = resolveMediaUrl(avatarUrl),
)

fun UserPayload.toRequest() = UserRequestDto(
    username = username,
    email = email,
    firstName = firstName,
    lastName = lastName,
    isStaff = isStaff,
    isActive = isActive,
    password = password,
)

fun UserPayload.toUpdateRequest() = UserUpdateRequestDto(
    email = email,
    firstName = firstName,
    lastName = lastName,
    isStaff = isStaff,
    isActive = isActive,
)
