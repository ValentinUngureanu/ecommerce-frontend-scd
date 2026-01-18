package com.ecommerce.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ecommerce.app.ui.components.ProfileMenuItem
import com.ecommerce.app.ui.navigation.Screen
import com.ecommerce.app.util.SessionManager
import com.ecommerce.app.viewmodel.AuthViewModel

@Composable
fun ProfileScreen(
    navController: NavController,
    sessionManager: SessionManager,
    authViewModel: AuthViewModel
) {
    val user = authViewModel.currentUser
    val userId = sessionManager.getUserId()

    LaunchedEffect(Unit) {
        if (userId != -1L && authViewModel.currentUser == null) {
            authViewModel.loadUserProfile(userId)
        }
    }

    var profileImageUrl by remember { mutableStateOf("") }
    var showPhotoDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // --- HEADER MODERN CU BUTON BACK ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp) // Redus înălțimea pentru că am scos scrisul
            ) {
                // Fundalul cu Gradient curbat
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.8f)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                )
                            ),
                            shape = RoundedCornerShape(bottomStart = 50.dp, bottomEnd = 50.dp)
                        )
                )

                // --- BUTON BACK (In locul scrisului de sus) ---
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .padding(top = 20.dp, start = 16.dp)
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Înapoi",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Avatarul "Floating" central
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Surface(
                            modifier = Modifier.size(120.dp),
                            shape = CircleShape,
                            shadowElevation = 10.dp,
                            color = Color.White
                        ) {
                            Surface(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .fillMaxSize(),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                if (user?.profilePictureUrl.isNullOrEmpty()) {
                                    Icon(
                                        Icons.Default.Person,
                                        null,
                                        Modifier.padding(25.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    AsyncImage(
                                        model = user?.profilePictureUrl,
                                        contentDescription = "Poza Profil",
                                        modifier = Modifier.clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }

                        // Butonul mic de Editare
                        FilledIconButton(
                            onClick = {
                                profileImageUrl = user?.profilePictureUrl ?: ""
                                showPhotoDialog = true
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .border(2.dp, Color.White, CircleShape),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Icon(Icons.Default.AddAPhoto, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // --- INFO UTILIZATOR (Acum sub poză) ---
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = user?.username ?: "Utilizator",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Text(
                text = user?.email ?: "Se încarcă datele...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // --- MENIU ACȚIUNI ---
            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        ProfileMenuItem(
                            title = "Produsele Mele",
                            subtitle = "Anunțurile tale active",
                            icon = Icons.Default.Inventory,
                            onClick = { }
                        )
                        ProfileMenuItem(
                            title = "Setări Cont",
                            subtitle = "Date personale și securitate",
                            icon = Icons.Default.Settings,
                            onClick = { }
                        )
                        ProfileMenuItem(
                            title = "Deconectare",
                            subtitle = "Ieșire din cont",
                            icon = Icons.Default.Logout,
                            isError = true,
                            onClick = {
                                sessionManager.logout()
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Dialogul de update rămâne la fel
    if (showPhotoDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoDialog = false },
            title = { Text("Schimbă poza de profil") },
            text = {
                OutlinedTextField(
                    value = profileImageUrl,
                    onValueChange = { profileImageUrl = it },
                    label = { Text("Link URL imagine") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (profileImageUrl.isNotEmpty()) {
                        authViewModel.updateProfilePicture(userId, profileImageUrl)
                    }
                    showPhotoDialog = false
                }) { Text("Salvează") }
            },
            dismissButton = {
                TextButton(onClick = { showPhotoDialog = false }) { Text("Anulează") }
            }
        )
    }
}