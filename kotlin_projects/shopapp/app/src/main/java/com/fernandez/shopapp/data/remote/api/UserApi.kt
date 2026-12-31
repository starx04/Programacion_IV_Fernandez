package com.fernandez.shopapp.data.remote.api

import com.fernandez.shopapp.data.remote.dto.NotificationRequestDto
import com.fernandez.shopapp.data.remote.dto.NotificationResultDto
import com.fernandez.shopapp.data.remote.dto.PaginatedDto
import com.fernandez.shopapp.data.remote.dto.StaffRequestDto
import com.fernandez.shopapp.data.remote.dto.ToggleActiveResponseDto
import com.fernandez.shopapp.data.remote.dto.UserDto
import com.fernandez.shopapp.data.remote.dto.UserRequestDto
import com.fernandez.shopapp.data.remote.dto.UserStatsDto
import com.fernandez.shopapp.data.remote.dto.UserUpdateRequestDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface UserApi {
    @GET("users/")
    suspend fun getUsers(
        @Query("search") search: String? = null,
        @Query("is_staff") isStaff: Boolean? = null,
        @Query("is_active") isActive: Boolean? = null,
        @Query("page") page: Int? = null,
    ): Response<PaginatedDto<UserDto>>

    @GET("users/{id}/")
    suspend fun getUser(@Path("id") id: Int): Response<UserDto>

    @POST("users/")
    suspend fun createUser(@Body body: UserRequestDto): Response<UserDto>

    @PATCH("users/{id}/")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body body: UserUpdateRequestDto,
    ): Response<UserDto>

    @PATCH("users/{id}/")
    suspend fun setStaff(@Path("id") id: Int, @Body body: StaffRequestDto): Response<UserDto>

    @DELETE("users/{id}/")
    suspend fun deleteUser(@Path("id") id: Int): Response<Unit>

    @POST("users/{id}/toggle-active/")
    suspend fun toggleActive(@Path("id") id: Int): Response<ToggleActiveResponseDto>

    @GET("users/profile/")
    suspend fun getProfile(): Response<UserDto>

    @Multipart
    @PATCH("users/profile/")
    suspend fun uploadAvatar(@Part avatar: MultipartBody.Part): Response<UserDto>

    @POST("emails/send/")
    suspend fun sendNotification(@Body body: NotificationRequestDto): Response<NotificationResultDto>

    @GET("users/stats/")
    suspend fun getStats(): Response<UserStatsDto>
}
