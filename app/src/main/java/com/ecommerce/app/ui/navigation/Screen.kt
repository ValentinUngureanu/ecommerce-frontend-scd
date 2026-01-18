package com.ecommerce.app.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Cart : Screen("cart")
    object Profile : Screen("profile")
    object Details : Screen("details/{productId}") {
        const val ARG_PRODUCT_ID = "productId"

        fun createRoute(productId: Long) = "details/$productId"
    }
}