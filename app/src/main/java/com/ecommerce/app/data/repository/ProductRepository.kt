package com.ecommerce.app.data.repository

import com.ecommerce.app.data.model.Product

interface ProductRepository {
    suspend fun getAllProducts(): Result<List<Product>>
    suspend fun addProduct(product: Product): Result<Product>
    suspend fun updateProduct(id: Long, userId: Long, product: Product): Result<Product>
    suspend fun deleteProduct(id: Long, userId: Long): Result<Unit>
    suspend fun getProductsByUser(userId: Long): Result<List<Product>>
}