package com.fernandez.shopapp.data.repository

import com.fernandez.shopapp.data.remote.api.ProductApi
import com.fernandez.shopapp.data.remote.dto.ActiveRequestDto
import com.fernandez.shopapp.data.remote.dto.RestockRequestDto
import com.fernandez.shopapp.data.remote.dto.toDomain
import com.fernandez.shopapp.data.remote.dto.toRequest
import com.fernandez.shopapp.domain.model.ImageFile
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.model.ProductFilters
import com.fernandez.shopapp.domain.model.ProductPayload
import com.fernandez.shopapp.domain.repository.ProductRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApi,
) : ProductRepository {

    override suspend fun getProducts(filters: ProductFilters): Result<Pair<List<Product>, Int>> =
        apiCall { api.getProducts(filters.toQueryMap()) }
            .map { page -> page.results.map { it.toDomain() } to page.count }

    override suspend fun getProduct(id: Int): Result<Product> =
        apiCall { api.getProduct(id) }.map { it.toDomain() }

    override suspend fun createProduct(payload: ProductPayload): Result<Product> =
        apiCall { api.createProduct(payload.toRequest()) }.map { it.toDomain() }

    override suspend fun updateProduct(id: Int, payload: ProductPayload): Result<Product> =
        apiCall { api.updateProduct(id, payload.toRequest()) }.map { it.toDomain() }

    override suspend fun setActive(id: Int, active: Boolean): Result<Product> =
        apiCall { api.setActive(id, ActiveRequestDto(active)) }.map { it.toDomain() }

    override suspend fun deleteProduct(id: Int): Result<Unit> =
        apiCallUnit { api.deleteProduct(id) }

    override suspend fun restock(id: Int, quantity: Int): Result<Int> =
        apiCall { api.restock(id, RestockRequestDto(quantity)) }.map { it.newStock }

    override suspend fun uploadImage(id: Int, image: ImageFile): Result<Product> =
        apiCall { api.uploadImage(id, image.toPart("image")) }.map { it.toDomain() }

    override suspend fun getStats(): Result<Map<String, Any>> =
        apiCall { api.getStats() }.map { s ->
            mapOf(
                "total_active" to s.totalActive,
                "total_inactive" to s.totalInactive,
                "avg_price" to (s.avgPrice ?: 0.0),
                "total_stock" to (s.totalStock ?: 0),
                "out_of_stock" to s.outOfStock,
            )
        }
}

/** Solo se envían los filtros con valor; la página y su tamaño van siempre. */
internal fun ProductFilters.toQueryMap(): Map<String, String> = buildMap {
    search?.let { put("search", it) }
    category?.let { put("category", it.toString()) }
    priceMin?.let { put("price_min", it.toString()) }
    priceMax?.let { put("price_max", it.toString()) }
    stockMin?.let { put("stock_min", it.toString()) }
    isActive?.let { put("is_active", it.toString()) }
    ordering?.let { put("ordering", it) }
    put("page", page.toString())
    put("page_size", pageSize.toString())
}
