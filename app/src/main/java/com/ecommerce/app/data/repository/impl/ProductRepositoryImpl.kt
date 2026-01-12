package com.ecommerce.app.data.repository.impl

import com.ecommerce.app.data.model.Product
import com.ecommerce.app.data.network.ApiService
import com.ecommerce.app.data.repository.ProductRepository

class ProductRepositoryImpl(
    private val apiService: ApiService
) : ProductRepository {
    override suspend fun getAllProducts(): Result<List<Product>> {
        return try {
            val response = apiService.getAllProducts()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)

        }
    }
}