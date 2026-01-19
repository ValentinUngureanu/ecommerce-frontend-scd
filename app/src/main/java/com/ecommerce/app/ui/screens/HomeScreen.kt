package com.ecommerce.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ecommerce.app.data.model.Product
import com.ecommerce.app.ui.components.ProductCard
import com.ecommerce.app.ui.components.TopBar
import com.ecommerce.app.ui.state.ProductUiState
import com.ecommerce.app.util.SessionManager
import com.ecommerce.app.viewmodel.ProductViewModel


@Composable

fun HomeScreen(
    viewModel: ProductViewModel, sessionManager: SessionManager, onProductClick: (Product) -> Unit, onCartClick: () -> Unit, onProfileClick: () -> Unit
) {
    val profileUrl = sessionManager.getProfilePictureUrl()
    val state = viewModel.uiState

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        when (state) {
            is ProductUiState.Success -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(
                        top = 100.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 16.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.products) { product ->
                        ProductCard(product = product, onClick = { onProductClick(product)}, onAddToCart = { })
                    }
                }
            }

            is ProductUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            else -> {}
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            tonalElevation = 25.dp
        ) {
            Column {
                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                TopBar(
                    onSearch = { viewModel.searchProducts(it) },
                    onProfileClick = onProfileClick,
                    onNotificationsClick = { },
                    onCartClick = onCartClick,
                    profileImageUrl = profileUrl
                )
            }
        }
    }
}