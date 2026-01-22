package com.ecommerce.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.ecommerce.app.data.network.RetrofitClient
import com.ecommerce.app.data.repository.impl.AuthRepositoryImpl
import com.ecommerce.app.data.repository.impl.CartRepositoryImpl
import com.ecommerce.app.data.repository.impl.OrderRepositoryImpl
import com.ecommerce.app.data.repository.impl.ProductRepositoryImpl
import com.ecommerce.app.ui.navigation.NavGraph
import com.ecommerce.app.ui.theme.EcommerceAppTheme
import com.ecommerce.app.util.SessionManager
import com.ecommerce.app.viewmodel.AuthViewModel
import com.ecommerce.app.viewmodel.ProductViewModel
import com.ecommerce.app.viewmodel.ViewModelFactory


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        val apiService = RetrofitClient.instance
        val sessionManager = SessionManager(this)
        val productRepository = ProductRepositoryImpl(apiService)
        val authRepository = AuthRepositoryImpl(apiService)
        val cartRepository = CartRepositoryImpl(apiService)
        val orderRepository = OrderRepositoryImpl(apiService)

        val factory = ViewModelFactory(
            productRepository = productRepository,
            authRepository = authRepository,
            cartRepository = cartRepository,
            orderRepository = orderRepository,
            sessionManager = sessionManager
        )
        val productViewModel = ViewModelProvider(this, factory)[ProductViewModel::class.java]
        val authViewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]
        val cartViewModel =
            ViewModelProvider(this, factory)[com.ecommerce.app.viewmodel.CartViewModel::class.java]

        setContent {

            EcommerceAppTheme() {
                val navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    productViewModel = productViewModel,
                    authViewModel = authViewModel,
                    cartViewModel = cartViewModel,
                    sessionManager = sessionManager
                )
            }
        }
    }
}


