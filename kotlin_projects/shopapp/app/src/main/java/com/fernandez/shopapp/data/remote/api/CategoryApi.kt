package com.fernandez.shopapp.data.remote.api

import com.fernandez.shopapp.data.remote.dto.ActiveRequestDto
import com.fernandez.shopapp.data.remote.dto.CategoryDto
import com.fernandez.shopapp.data.remote.dto.CategoryRequestDto
import com.fernandez.shopapp.data.remote.dto.CategoryStatsDto
import com.fernandez.shopapp.data.remote.dto.PaginatedDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CategoryApi {
    /** Sin page_size el backend devuelve solo 10 y faltarían categorías en filtros y formularios; 100 es su máximo. */
    @GET("categories/")
    suspend fun getCategories(@Query("page_size") pageSize: Int = 100): Response<PaginatedDto<CategoryDto>>

    @GET("categories/{id}/")
    suspend fun getCategory(@Path("id") id: Int): Response<CategoryDto>

    @POST("categories/")
    suspend fun createCategory(@Body body: CategoryRequestDto): Response<CategoryDto>

    @PATCH("categories/{id}/")
    suspend fun updateCategory(
        @Path("id") id: Int,
        @Body body: CategoryRequestDto,
    ): Response<CategoryDto>

    @PATCH("categories/{id}/")
    suspend fun setActive(@Path("id") id: Int, @Body body: ActiveRequestDto): Response<CategoryDto>

    @DELETE("categories/{id}/")
    suspend fun deleteCategory(@Path("id") id: Int): Response<Unit>

    @GET("categories/stats/")
    suspend fun getStats(): Response<CategoryStatsDto>
}
