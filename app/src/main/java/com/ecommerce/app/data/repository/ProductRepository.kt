package com.ecommerce.app.data.repository

import com.ecommerce.app.data.model.Product

interface ProductRepository {
    suspend fun getAllProducts(): Result<List<Product>>
    suspend fun addProduct(product: Product): Product
    suspend fun updateProduct(id: Long, product: Product): Product
    suspend fun deleteProduct(id: Long): Boolean
}