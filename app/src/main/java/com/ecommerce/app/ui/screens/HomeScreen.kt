package com.ecommerce.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ecommerce.app.data.model.Product
import com.ecommerce.app.ui.components.ProductCard
import com.ecommerce.app.ui.components.TopBar
import com.ecommerce.app.ui.state.ProductUiState
import com.ecommerce.app.util.SessionManager
import com.ecommerce.app.viewmodel.AuthViewModel
import com.ecommerce.app.viewmodel.CartViewModel
import com.ecommerce.app.viewmodel.ProductViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ProductViewModel,
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel,
    sessionManager: SessionManager,
    onProductClick: (Product) -> Unit,
    onCartClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showPriceFilterDialog by remember { mutableStateOf(false) }

    val currentUser = authViewModel.currentUser
    val profileUrl = currentUser?.profilePictureUrl ?: sessionManager.getProfilePictureUrl()
    val state = viewModel.uiState

    val categories = listOf("Electronice", "Fashion", "Casă", "Sport", "Auto")
    val locations = listOf("București", "Cluj", "Timișoara", "Iași", "Brașov")

    LaunchedEffect(Unit) {
        val savedId = sessionManager.getUserId()
        if (savedId != -1L && authViewModel.currentUser == null) {
            authViewModel.loadUserProfile(savedId)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 8.dp
            ) {
                Column {
                    Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

                    TopBar(
                        profileImageUrl = profileUrl,
                        notificationCount = cartViewModel.notifications.size,
                        onSearch = { query -> viewModel.searchProducts(query) },
                        onProfileClick = onProfileClick,
                        onNotificationsClick = { showNotificationsDialog = true },
                        onCartClick = onCartClick
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 8.dp)) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    SuggestionChip(
                                        onClick = { viewModel.loadProducts() },
                                        label = { Text("Toate") }
                                    )
                                }
                                items(categories) { cat ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { viewModel.filterByCategory(cat) },
                                        label = { Text(cat) }
                                    )
                                }
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                items(locations) { loc ->
                                    AssistChip(
                                        onClick = { viewModel.filterByLocation(loc) },
                                        label = { Text(loc) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.LocationOn,
                                                null,
                                                Modifier.size(14.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { showPriceFilterDialog = true },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (state) {
                is ProductUiState.Success -> {
                    if (state.products.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Nu am găsit produse.", color = Color.Gray)
                            TextButton(onClick = { viewModel.loadProducts() }) {
                                Text("Resetează filtrele")
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.products) { product ->
                                ProductCard(
                                    product = product,
                                    onClick = { onProductClick(product) },
                                    onAddToCart = {
                                        cartViewModel.addToCart(product)
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(
                                                message = "${product.name} adăugat în coș!",
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                is ProductUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(
                        Alignment.Center
                    )
                )

                is ProductUiState.Error -> Text(
                    "Eroare...",
                    Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (showPriceFilterDialog) {
        PriceFilterDialog(
            initialRange = viewModel.priceRange,
            onDismiss = { showPriceFilterDialog = false },
            onPriceSelected = { range ->
                viewModel.filterByPrice(range)
                showPriceFilterDialog = false
            }
        )
    }

    if (showNotificationsDialog) {
        Dialog(onDismissRequest = { showNotificationsDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Notificări",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { cartViewModel.clearNotifications() }) {
                            Text("Șterge tot", color = MaterialTheme.colorScheme.error)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    if (cartViewModel.notifications.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Nu ai notificări noi", color = Color.Gray)
                        }
                    } else {
                        LazyColumn {
                            items(cartViewModel.notifications) { notification ->
                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(
                                        notification.message,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        notification.time,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.Gray
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(top = 12.dp),
                                        thickness = 0.5.dp,
                                        color = Color.LightGray.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PriceFilterDialog(
    initialRange: ClosedFloatingPointRange<Float>,
    onDismiss: () -> Unit,
    onPriceSelected: (ClosedFloatingPointRange<Float>) -> Unit
) {
    var sliderPosition by remember { mutableStateOf(initialRange) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Filtrează după preț",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                RangeSlider(
                    value = sliderPosition,
                    onValueChange = { sliderPosition = it },
                    valueRange = 0f..10000f,
                    steps = 100
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${sliderPosition.start.toInt()} RON")
                    Text("${sliderPosition.endInclusive.toInt()} RON")
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { onPriceSelected(sliderPosition) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Aplică")
                }
            }
        }
    }
}