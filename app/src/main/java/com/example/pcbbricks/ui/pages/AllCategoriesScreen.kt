package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.layout.size

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import com.example.pcbbricks.R
import com.example.pcbbricks.model.CategoryData
import com.example.pcbbricks.ui.theme.YellowPrimary

// Defined Product data class locally to remove dependency and fix all errors.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllCategoriesScreen(navController: NavController, isAdmin: Boolean = false, viewModel: AllCategoriesViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(YellowPrimary)
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "All Categories",
                    color = Color.Black,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = if (isAdmin) Color.Black else Color.White,
                contentColor = if (isAdmin) Color.White else Color.Black
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = false,
                    onClick = { 
                        if (isAdmin) {
                            navController.navigate("admin_home")
                        } else {
                            navController.navigate("home/false") 
                        }
                    },
                    colors = if (isAdmin) NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        selectedIconColor = YellowPrimary,
                        selectedTextColor = YellowPrimary,
                        indicatorColor = Color.Transparent
                    ) else NavigationBarItemDefaults.colors()
                )
                NavigationBarItem(
                    icon = { 
                        Icon(
                            if (isAdmin) Icons.Filled.Menu else Icons.Filled.PlayArrow, 
                            contentDescription = if (isAdmin) "Categories" else "Play"
                        ) 
                    },
                    label = { Text(if (isAdmin) "Categories" else "Play") },
                    selected = true,
                    onClick = { },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = YellowPrimary,
                        selectedTextColor = YellowPrimary,
                        indicatorColor = if (isAdmin) Color.Transparent else Color.White
                    )
                )
                if (isAdmin) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.ListAlt, contentDescription = "Orders") },
                        label = { Text("Orders") },
                        selected = false,
                        onClick = { navController.navigate("orders_admin") },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Account") },
                    label = { Text("Account") },
                    selected = false,
                    onClick = { 
                        if (isAdmin) {
                            navController.navigate("admin_profile")
                        } else {
                            navController.navigate("customer_profile")
                        }
                    },
                    colors = if (isAdmin) NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color.Transparent
                    ) else NavigationBarItemDefaults.colors()
                )
                if (!isAdmin) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "Orders") },
                        label = { Text("Orders") },
                        selected = false,
                        onClick = { navController.navigate("cart") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize().background(if (isAdmin) Color.Black else Color.White)) {
            when (val currentState = state) {
                is CategoriesState.Loading -> {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = YellowPrimary
                    )
                }
                is CategoriesState.Error -> {
                    androidx.compose.material3.Text(
                        text = currentState.message,
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is CategoriesState.Success -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(currentState.categories) { category ->
                            CategoryItem(category = category, isAdmin = isAdmin, onClick = {
                                navController.navigate("category_products/${category.id}/${category.name}/$isAdmin")
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryItem(category: CategoryData, isAdmin: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = if (isAdmin) Color(0xFF1A1A1A) else Color.White)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val imageRes = when (category.name.lowercase()) {
                "cement bricks" -> R.drawable.cementbricks
                "zig zag brick" -> R.drawable.zigzagbrick
                "circle cement manhole cover" -> R.drawable.circularcementmanholecover
                "cement ring size:2.5,3,3,4" -> R.drawable.cementring
                "1.5 units" -> R.drawable.units1_5
                "2 units" -> R.drawable.units2
                "survey poles" -> R.drawable.surveypoles
                "cement sheets" -> R.drawable.cementsheets
                "steel" -> R.drawable.steelrods
                "cement" -> R.drawable.cementbag
                else -> R.drawable.card // Default placeholder
            }

            Image(
                painter = painterResource(id = imageRes),
                contentDescription = category.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.5f)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = category.name,
                color = if (isAdmin) Color.White else Color.Black,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}
