package com.fernandez.shopapp.data.remote.api

import com.fernandez.shopapp.data.remote.dto.ActiveRequestDto
import com.fernandez.shopapp.data.remote.dto.PaginatedDto
import com.fernandez.shopapp.data.remote.dto.ProductDto
import com.fernandez.shopapp.data.remote.dto.ProductRequestDto
import com.fernandez.shopapp.data.remote.dto.ProductStatsDto
import com.fernandez.shopapp.data.remote.dto.RestockRequestDto
import com.fernandez.shopapp.data.remote.dto.RestockResponseDto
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
import retrofit2.http.QueryMap

interface ProductApi {
    /** Los filtros van como query params (search, category, ordering, page, page_size...). */
    @GET("products/")
    suspend fun getProducts(@QueryMap filters: Map<String, String>): Response<PaginatedDto<ProductDto>>

    @GET("products/{id}/")
    suspend fun getProduct(@Path("id") id: Int): Response<ProductDto>

    @GET("products/available/")
    suspend fun getAvailable(): Response<PaginatedDto<ProductDto>>

    @POST("products/")
    suspend fun createProduct(@Body body: ProductRequestDto): Response<ProductDto>

    @PATCH("products/{id}/")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @Body body: ProductRequestDto,
    ): Response<ProductDto>

    @PATCH("products/{id}/")
    suspend fun setActive(@Path("id") id: Int, @Body body: ActiveRequestDto): Response<ProductDto>

    /** El mismo PATCH acepta multipart con la foto en el campo "image" (solo staff). */
    @Multipart
    @PATCH("products/{id}/")
    suspend fun uploadImage(@Path("id") id: Int, @Part image: MultipartBody.Part): Response<ProductDto>

    @DELETE("products/{id}/")
    suspend fun deleteProduct(@Path("id") id: Int): Response<Unit>

    @POST("products/{id}/restock/")
    suspend fun restock(
        @Path("id") id: Int,
        @Body body: RestockRequestDto,
    ): Response<RestockResponseDto>

    @GET("products/stats/")
    suspend fun getStats(): Response<ProductStatsDto>
}
