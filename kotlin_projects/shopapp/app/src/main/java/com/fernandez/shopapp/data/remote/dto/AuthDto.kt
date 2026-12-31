package com.fernandez.shopapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val username: String,
    val password: String,
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    @SerializedName("password2") val password2: String,
)

data class TokenRefreshRequest(val refresh: String)

data class LogoutRequest(val refresh: String)

data class PasswordResetRequest(val email: String)

data class PasswordResetConfirmRequest(
    val uid: String,
    val token: String,
    @SerializedName("new_password") val newPassword: String,
    @SerializedName("new_password2") val newPassword2: String,
)

data class AuthResponseDto(
    val access: String,
    val refresh: String,
    @SerializedName("user_id") val userId: Int,
    val username: String,
    val email: String,
    @SerializedName("is_staff") val isStaff: Boolean,
)

/**
 * ShopAPI rota el refresh token en cada renovación: invalida el enviado y devuelve uno nuevo.
 * Es nullable solo por si algún backend no lo rotara.
 */
data class TokenRefreshResponseDto(
    val access: String,
    val refresh: String?,
)
