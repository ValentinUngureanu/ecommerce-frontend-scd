package com.ecommerce.app.data.repository

import com.ecommerce.app.data.model.Product
import retrofit2.Response

interface ProductRepository {
    suspend fun getAllProducts(): Result<List<Product>>
    suspend fun addProduct(product: Product): Result<Product>
    suspend fun updateProduct(id: Long, userId: Long, product: Product): Result<Product>
    suspend fun deleteProduct(id: Long, userId: Long): Result<Unit>
    suspend fun getProductsByUser(userId: Long): Result<List<Product>>
    suspend fun getByCategory(category: String): Response<List<Product>>
    suspend fun getByLocation(location: String): Response<List<Product>>
    suspend fun getByPriceRange(min: Double, max: Double): Response<List<Product>>
    suspend fun getAdvancedFilter(category: String, location: String): Response<List<Product>>
}