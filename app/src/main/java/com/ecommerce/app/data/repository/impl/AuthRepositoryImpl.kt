package com.ecommerce.app.data.repository.impl

import com.ecommerce.app.data.model.User
import com.ecommerce.app.data.network.ApiService
import com.ecommerce.app.data.repository.AuthRepository
import retrofit2.Response

class AuthRepositoryImpl(private val apiService: ApiService) : AuthRepository {

    override suspend fun login(user: User): Response<User> {
        return apiService.login(user)
    }

    override suspend fun register(user: User): Response<User> {
        return apiService.register(user)
    }

    override suspend fun updateUser(id: Long, user: User): Response<User> {
        return apiService.updateUser(id, user)
    }

    override suspend fun getUserById(id: Long): Response<User> {
        return apiService.getUserById(id)
    }
}