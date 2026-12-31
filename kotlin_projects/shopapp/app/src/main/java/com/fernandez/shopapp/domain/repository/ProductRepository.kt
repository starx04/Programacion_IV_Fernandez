package com.fernandez.shopapp.domain.repository

import com.fernandez.shopapp.domain.model.ImageFile
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.model.ProductFilters
import com.fernandez.shopapp.domain.model.ProductPayload

interface ProductRepository {
    /** Devuelve la página pedida y el total de productos que cumplen los filtros. */
    suspend fun getProducts(filters: ProductFilters): Result<Pair<List<Product>, Int>>
    suspend fun getProduct(id: Int): Result<Product>
    suspend fun createProduct(payload: ProductPayload): Result<Product>
    suspend fun updateProduct(id: Int, payload: ProductPayload): Result<Product>
    suspend fun setActive(id: Int, active: Boolean): Result<Product>
    suspend fun deleteProduct(id: Int): Result<Unit>
    suspend fun restock(id: Int, quantity: Int): Result<Int>
    /** Reemplaza la foto y devuelve el producto actualizado. */
    suspend fun uploadImage(id: Int, image: ImageFile): Result<Product>
    suspend fun getStats(): Result<Map<String, Any>>
}
