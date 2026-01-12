package com.ecommerce.app.ui.navigation


import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ecommerce.app.ui.screens.HomeScreen
import com.ecommerce.app.ui.screens.ProductDetailScreen
import com.ecommerce.app.ui.state.ProductUiState
import com.ecommerce.app.viewmodel.ProductViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: ProductViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        // Ecranul 1: Home
        composable(route = Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onProductClick = { product ->
                    // Navigăm către detalii folosind ID-ul produsului
                    navController.navigate(Screen.Details.createRoute(product.id ?: 0))
                }
            )
        }

        // Ecranul 2: Detalii
        composable(
            route = Screen.Details.route,
            arguments = listOf(
                navArgument(Screen.Details.ARG_PRODUCT_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            // Extragem ID-ul din rută
            val productId = backStackEntry.arguments?.getLong(Screen.Details.ARG_PRODUCT_ID)

            // Căutăm produsul în lista din ViewModel
            val product = (viewModel.uiState as? ProductUiState.Success)
                ?.products?.find { it.id == productId }

            if (product != null) {
                ProductDetailScreen(
                    product = product,
                    onBackClick = { navController.popBackStack() },
                    onAddToCart = { /* Aici vei pune logica de coș mai târziu */ }
                )
            }
        }
    }
}