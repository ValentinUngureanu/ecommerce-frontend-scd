package com.ecommerce.app.data.repository

import com.ecommerce.app.data.model.User
import retrofit2.Response

interface AuthRepository {
    suspend fun login(user: User): Response<User>
    suspend fun register(user: User): Response<User>
    suspend fun updateUser(id: Long, user: User): Response<User>
    suspend fun getUserById(id: Long): Response<User>
}