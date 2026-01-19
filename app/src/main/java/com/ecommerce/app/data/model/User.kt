package com.ecommerce.app.data.model

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id")
    val id: Long? = null,
    val username: String? = null,
    val email: String? = null,
    val password: String? = null,
    @SerializedName("profilePictureUrl")
    val profilePictureUrl: String? = null,
    val role: String? = null,
    val phone: String? = null,
    val location: String? = null
)