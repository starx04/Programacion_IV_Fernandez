package com.fernandez.shopapp.data.repository

import com.fernandez.shopapp.data.remote.api.CategoryApi
import com.fernandez.shopapp.data.remote.dto.ActiveRequestDto
import com.fernandez.shopapp.data.remote.dto.toDomain
import com.fernandez.shopapp.data.remote.dto.toRequest
import com.fernandez.shopapp.domain.model.Category
import com.fernandez.shopapp.domain.model.CategoryPayload
import com.fernandez.shopapp.domain.repository.CategoryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val api: CategoryApi,
) : CategoryRepository {

    override suspend fun getCategories(): Result<List<Category>> = apiCall {
        api.getCategories()
    }.map { page -> page.results.map { it.toDomain() } }

    override suspend fun getCategory(id: Int): Result<Category> =
        apiCall { api.getCategory(id) }.map { it.toDomain() }

    override suspend fun createCategory(payload: CategoryPayload): Result<Category> =
        apiCall { api.createCategory(payload.toRequest()) }.map { it.toDomain() }

    override suspend fun updateCategory(id: Int, payload: CategoryPayload): Result<Category> =
        apiCall { api.updateCategory(id, payload.toRequest()) }.map { it.toDomain() }

    override suspend fun setActive(id: Int, active: Boolean): Result<Category> =
        apiCall { api.setActive(id, ActiveRequestDto(active)) }.map { it.toDomain() }

    override suspend fun deleteCategory(id: Int): Result<Unit> =
        apiCallUnit { api.deleteCategory(id) }

    override suspend fun getStats(): Result<Map<String, Any>> =
        apiCall { api.getStats() }.map { s ->
            mapOf("total" to s.total, "active" to s.active, "inactive" to s.inactive)
        }
}
