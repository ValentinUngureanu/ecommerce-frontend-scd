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
    override suspend fun addProduct(product: Product): Product {
        return apiService.addProduct(product)
    }

    override suspend fun updateProduct(id: Long, product: Product): Product {
        return apiService.updateProduct(id, product)
    }

    override suspend fun deleteProduct(id: Long): Boolean {
        val response = apiService.deleteProduct(id)
        return response.isSuccessful
    }
}