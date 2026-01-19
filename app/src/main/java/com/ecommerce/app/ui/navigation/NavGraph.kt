package com.ecommerce.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ecommerce.app.data.model.Product
import com.ecommerce.app.ui.screens.*
import com.ecommerce.app.ui.state.ProductUiState
import com.ecommerce.app.util.SessionManager
import com.ecommerce.app.viewmodel.ProductViewModel
import com.ecommerce.app.viewmodel.AuthViewModel


@Composable
fun NavGraph(
    navController: NavHostController,
    productViewModel: ProductViewModel,
    authViewModel: AuthViewModel,
    sessionManager: SessionManager
) {
    val startRoute = if (sessionManager.isLoggedIn()) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startRoute
    ) {

        composable(route = Screen.Login.route) {
            LoginScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }

        composable(route = Screen.Register.route) {
            RegisterScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }


        composable(route = Screen.Home.route) {
            HomeScreen(
                viewModel = productViewModel,
                onProductClick = { product ->
                    navController.navigate(Screen.Details.createRoute(product.id ?: 0))
                },
                onCartClick = {
                    navController.navigate(Screen.Cart.route)
                },
                onProfileClick = {
                    navController.navigate(Screen.Profile.route)
                },
                sessionManager = sessionManager,
                authViewModel = authViewModel
            )
        }

        composable(
            route = Screen.Details.route,
            arguments = listOf(
                navArgument(Screen.Details.ARG_PRODUCT_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong(Screen.Details.ARG_PRODUCT_ID)
            val product = (productViewModel.uiState as? ProductUiState.Success)
                ?.products?.find { it.id == productId }

            if (product != null) {
                ProductDetailScreen(
                    product = product,
                    onBackClick = { navController.popBackStack() },
                    onAddToCart = { /* Logica de coș */ }
                )
            }
        }

        composable(route = Screen.Cart.route) {
            CartScreen(
                cartItems = emptyList(),
                onBackClick = { navController.popBackStack() },
                onRemoveItem = { /* Logica */ },
                onCheckoutClick = { /* Logica */ }
            )
        }
        composable(route = Screen.Profile.route) {
            ProfileScreen(
                navController = navController,
                sessionManager = sessionManager,
                authViewModel = authViewModel
            )
        }
        composable(Screen.AddProduct.route) {
            // Încercăm să recuperăm produsul dacă navigăm din MyProducts (Edit)
            val productToEdit = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<Product>("product_to_edit")

            AddProductScreen(
                navController = navController,
                productViewModel = productViewModel,
                sessionManager = sessionManager,

            )

            // Opțional: Ștergem produsul din handle după ce l-am citit ca să nu
            // rămână acolo la următoarea deschidere a ecranului
            LaunchedEffect(Unit) {
                navController.previousBackStackEntry?.savedStateHandle?.remove<Product>("product_to_edit")
            }
        }

        composable(Screen.MyProducts.route) {
            MyProductsScreen(navController, productViewModel, sessionManager)
        }

        composable(Screen.MyProducts.route) {
            MyProductsScreen(navController, productViewModel, sessionManager)
        }
        // În NavGraph.kt, adaugă această destinație:
        composable(
            route = "edit_product/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L

            // Căutăm produsul în lista de "Produsele Mele" din ViewModel
            val product = productViewModel.myProducts.collectAsState().value.find { it.id == productId }

            if (product != null) {
                EditProductScreen(
                    navController = navController,
                    productViewModel = productViewModel,
                    sessionManager = sessionManager,
                    product = product
                )
            } else {
                // Dacă dintr-un motiv anume produsul nu e găsit, ne întoarcem
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable("settings") {
            SettingsScreen(
                navController = navController,
                authViewModel = authViewModel, // ViewModel-ul care are currentUser
                sessionManager = sessionManager
            )
        }
    }
}