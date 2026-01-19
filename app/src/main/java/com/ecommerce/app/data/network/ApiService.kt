package com.ecommerce.app.data.network

import com.ecommerce.app.data.model.CartItem
import com.ecommerce.app.data.model.OrderHistoryItem
import com.ecommerce.app.data.model.OrderResponse
import com.ecommerce.app.data.model.Product
import com.ecommerce.app.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("api/users/register")
    suspend fun register(@Body user: User): Response<User>

    @POST("api/users/login")
    suspend fun login(@Body loginDetails: User): Response<User>

    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Long,
        @Body user: User
    ): Response<User>

    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") id: Long): Response<User>

    @GET("api/products")
    suspend fun getAllProducts(): List<Product>


    @POST("api/products/add")
    suspend fun addProduct(@Body product: Product): Response<Product>

    @PUT("api/products/update/{id}")
    suspend fun updateProduct(
        @Path("id") id: Long,
        @Query("userId") userId: Long,
        @Body product: Product
    ): Response<Product>

    @DELETE("api/products/delete/{id}")
    suspend fun deleteProduct(
        @Path("id") id: Long,
        @Query("userId") userId: Long
    ): Response<Unit>

    @GET("api/products/user/{userId}")
    suspend fun getProductsByUser(@Path("userId") userId: Long): List<Product>

    // ApiService.kt
    @GET("api/cart/user/{userId}")
    suspend fun getCart(@Path("userId") userId: Long): Response<List<CartItem>>

    @POST("api/cart/add")
    suspend fun addToCart(@Body request: Map<String, Long>): Response<Map<String, String>>

    @DELETE("api/cart/delete/{cartItemId}")
    suspend fun removeFromCart(@Path("cartItemId") cartItemId: Long): Response<Map<String, String>>

    @PUT("api/cart/update/{cartItemId}")
    suspend fun updateQuantity(
        @Path("cartItemId") cartItemId: Long,
        @Body request: Map<String, Int>
    ): Response<Map<String, String>>

    @POST("api/orders/place")
    suspend fun placeOrder(
        @Query("userId") userId: Long
    ): Response<OrderResponse>

    @GET("api/orders/user/{userId}")
    suspend fun getMyOrders(
        @Path("userId") userId: Long
    ): Response<List<OrderHistoryItem>>

    @GET("api/products/category/{category}")
    suspend fun getByCategory(@Path("category") category: String): Response<List<Product>>

    @GET("api/products/location/{location}")
    suspend fun getByLocation(@Path("location") location: String): Response<List<Product>>

    @GET("api/products/filter")
    suspend fun getByPriceRange(
        @Query("min") min: Double,
        @Query("max") max: Double
    ): Response<List<Product>>

    @GET("api/products/filter/advanced")
    suspend fun getAdvancedFilter(
        @Query("category") category: String,
        @Query("location") location: String
    ): Response<List<Product>>
}