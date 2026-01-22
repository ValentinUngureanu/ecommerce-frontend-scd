package com.ecommerce.app.data.repository.impl

import com.ecommerce.app.data.model.Product
import com.ecommerce.app.data.network.ApiService
import com.ecommerce.app.data.repository.ProductRepository
import retrofit2.Response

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

    override suspend fun addProduct(product: Product): Result<Product> {
        return try {
            val response = apiService.addProduct(product)
            if (response.isSuccessful) Result.success(response.body()!!)
            else Result.failure(Exception("Cod eroare: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProduct(id: Long, userId: Long, product: Product): Result<Product> {
        return try {
            val response = apiService.updateProduct(id, userId, product)
            if (response.isSuccessful) Result.success(response.body()!!)
            else Result.failure(Exception("Nu s-a putut actualiza produsul"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteProduct(id: Long, userId: Long): Result<Unit> {
        return try {
            val response = apiService.deleteProduct(id, userId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {

                Result.failure(Exception("Eroare server: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProductsByUser(userId: Long): Result<List<Product>> {
        return try {
            val response = apiService.getProductsByUser(userId)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getByCategory(category: String): Response<List<Product>> {
        return apiService.getByCategory(category)
    }

    override suspend fun getByLocation(location: String): Response<List<Product>> {
        return apiService.getByLocation(location)
    }

    override suspend fun getByPriceRange(min: Double, max: Double): Response<List<Product>> {
        return apiService.getByPriceRange(min, max)
    }

    override suspend fun getAdvancedFilter(
        category: String,
        location: String
    ): Response<List<Product>> {
        return apiService.getAdvancedFilter(category, location)
    }
}