package com.fernandez.shopapp.data.remote.api

import com.fernandez.shopapp.data.remote.dto.AuthResponseDto
import com.fernandez.shopapp.data.remote.dto.LoginRequest
import com.fernandez.shopapp.data.remote.dto.LogoutRequest
import com.fernandez.shopapp.data.remote.dto.PasswordResetConfirmRequest
import com.fernandez.shopapp.data.remote.dto.PasswordResetRequest
import com.fernandez.shopapp.data.remote.dto.RegisterRequest
import com.fernandez.shopapp.data.remote.dto.TokenRefreshRequest
import com.fernandez.shopapp.data.remote.dto.TokenRefreshResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login/")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponseDto>

    @POST("auth/register/")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponseDto>

    @POST("auth/token/refresh/")
    suspend fun refreshToken(@Body body: TokenRefreshRequest): Response<TokenRefreshResponseDto>

    @POST("auth/logout/")
    suspend fun logout(@Body body: LogoutRequest): Response<Unit>

    @POST("auth/password-reset/")
    suspend fun requestPasswordReset(@Body body: PasswordResetRequest): Response<Unit>

    @POST("auth/password-reset/confirm/")
    suspend fun confirmPasswordReset(@Body body: PasswordResetConfirmRequest): Response<Unit>
}
