package com.ecommerce.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage // Asigură-te că ai acest import
import com.ecommerce.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    profileImageUrl: String?,
    onSearch: (String) -> Unit,
    onProfileClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onCartClick: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    println("DEBUG: URL-ul pozei este: $profileImageUrl")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // --- BOX PENTRU POZA DE PROFIL ---
        Box(
            modifier = Modifier
                .size(45.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .clickable { onProfileClick() }
        ) {
            if (profileImageUrl.isNullOrEmpty()) {
                // Dacă nu avem URL, punem o poză placeholder (default)
                Icon(
                    painter = painterResource(id = R.drawable.ic_launcher_background), // Sau un icon de Person
                    contentDescription = "Default Profile",
                    modifier = Modifier.fillMaxSize(),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            } else {
                // Încărcăm poza reală de pe server
                AsyncImage(
                    model = profileImageUrl,
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    // În caz că URL-ul e greșit, arată placeholder
                    error = painterResource(R.drawable.ic_launcher_background),
                    placeholder = painterResource(R.drawable.ic_launcher_background)
                )
            }
        }

        // --- TEXTFIELD PENTRU SEARCH ---
        TextField(
            value = text,
            onValueChange = { text = it; onSearch(it) },
            modifier = Modifier
                .weight(1f)
                .height(50.dp),
            placeholder = { Text("Search...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            shape = RoundedCornerShape(25.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )

        HeaderActionIcon(icon = Icons.Outlined.Notifications, onClick = onNotificationsClick)
        HeaderActionIcon(icon = Icons.Outlined.ShoppingCart, onClick = onCartClick)
    }
}