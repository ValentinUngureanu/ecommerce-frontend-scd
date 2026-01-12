package com.ecommerce.app.data.network

import com.ecommerce.app.data.model.Product
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @GET("api/products")
    suspend fun getAllProducts(): List<Product>

    @GET("api/products/category/{category}")
    suspend fun getByCategory(@Path("category") category: String): List<Product>

    @POST("api/products")
    suspend fun addProduct(@Body product: Product): Product
}