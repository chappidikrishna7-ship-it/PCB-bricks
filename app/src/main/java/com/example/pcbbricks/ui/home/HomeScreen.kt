package com.example.pcbbricks.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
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
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.pcbbricks.R
import com.example.pcbbricks.ui.theme.YellowPrimary
import com.example.pcbbricks.model.CategoryData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController, isAdmin: Boolean = false, viewModel: HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val homeState by viewModel.homeState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.initSession(context)
        viewModel.fetchData()
    }

    Scaffold(
        containerColor = Color.Black,
        bottomBar = {
            NavigationBar(
                containerColor = Color.Black,
                contentColor = Color.White
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = true,
                    onClick = { },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = YellowPrimary,
                        selectedTextColor = YellowPrimary,
                        indicatorColor = Color.Transparent
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Menu, contentDescription = "Categories") },
                    label = { Text("Categories") },
                    selected = false,
                    onClick = { navController.navigate("category_products/1/General/false") },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color.Transparent
                    )
                )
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
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color.Transparent
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart") },
                    label = { Text("Cart") },
                    selected = false,
                    onClick = {
                        if (isAdmin) {
                            navController.navigate("cart_admin")
                        } else {
                            navController.navigate("cart")
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.Black)
        ) {
            val currentState = homeState
            if (currentState is HomeState.Success) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        TopAppBar(sessionName = currentState.userName, navController = navController)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (!currentState.isSearching) {
                            AddressBar(address = currentState.userAddress ?: "No address available")
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        SearchBar(searchQuery, viewModel::onSearchQueryChange, navController)
                        
                        if (currentState.isSearching) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Text("Search Results", color = YellowPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                        } else {
                            Spacer(modifier = Modifier.height(16.dp))
                            ImageBanner()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Inventory Items", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                if (currentState.isSearching) {
                    // Search Results: Categories
                    if (currentState.filteredCategories.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text("Categories", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(vertical = 8.dp))
                        }
                        items(currentState.filteredCategories) { category ->
                            CategoryItem(category = category, onClick = {
                                navController.navigate("category_products/${category.id}/${category.name}/$isAdmin")
                            })
                        }
                    }

                    // Search Results: Products
                    if (currentState.filteredProducts.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text("Products", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                        }
                        items(currentState.filteredProducts, key = { it.id }) { product ->
                            ProductItem(product = product, onClick = {
                                navController.navigate("product_detail/${product.id}/$isAdmin")
                            })
                        }
                    }

                    if (currentState.filteredCategories.isEmpty() && currentState.filteredProducts.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("No results found for \"$searchQuery\"", color = Color.Gray)
                            }
                        }
                    }
                } else {
                    // Default View Items
                    items(currentState.products, key = { it.id }) { product ->
                        ProductItem(product = product, onClick = {
                            navController.navigate("product_detail/${product.id}/$isAdmin")
                        })
                    }
                }
            } else if (currentState is HomeState.Loading) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = YellowPrimary)
                    }
                }
            } else if (currentState is HomeState.Error) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(text = currentState.message, color = Color.Red, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
private fun TopAppBar(sessionName: String?, navController: NavHostController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(YellowPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Home, contentDescription = "Home Icon", tint = Color.Black)
            }
            if (!sessionName.isNullOrEmpty()) {
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Hi, $sessionName",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Icon(
                Icons.Filled.Star,
                contentDescription = "Subscription",
                tint = Color(0xFFFFD700), // Gold color for premium
                modifier = Modifier.clickable { navController.navigate("subscription") }
            )
            Icon(Icons.Filled.CreditCard, contentDescription = "Payment", tint = Color.White)
            Icon(Icons.Filled.LocalShipping, contentDescription = "Delivery", tint = Color.White)
            Image(
                painter = painterResource(id = R.drawable.profile_placeholder),
                contentDescription = "Profile",
                modifier = Modifier
                    .size(28.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .clickable { navController.navigate("customer_profile") },
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun AddressBar(address: String) {
    Text(
        text = "$address >",
        color = Color.White,
        fontSize = 12.sp,
        maxLines = 1
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(query: String, onQueryChange: (String) -> Unit, navController: NavHostController) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search products or categories", color = Color.Gray) },
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = "Search Icon", tint = Color.White)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Clear Search",
                    tint = Color.White,
                    modifier = Modifier.clickable { onQueryChange("") }
                )
            } else {
                Icon(
                    Icons.Filled.ShoppingCart,
                    contentDescription = "Cart Icon",
                    tint = Color.White,
                    modifier = Modifier.clickable { navController.navigate("cart") }
                )
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF333333),
            unfocusedContainerColor = Color(0xFF333333),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
private fun ImageBanner() {
    Image(
        painter = painterResource(id = R.drawable.card),
        contentDescription = "Padmavathi Cement Brik Work",
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp)),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun ProductItem(product: Product, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val imageUrl = remember(product.image) {
            val img = product.image.trim()
            if (img.isEmpty() || img == "null") {
                null
            } else if (img.startsWith("http")) {
                img
            } else {
                val baseUrl = com.example.pcbbricks.network.RetrofitClient.BASE_URL.trimEnd('/')
                val cleanedImg = img.trimStart('/')
                "$baseUrl/images/$cleanedImg"
            }
        }

        val fallbackPainter = remember(product.name) {
            when (product.name.lowercase()) {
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
                else -> R.drawable.card
            }
        }

        AsyncImage(
            model = imageUrl,
            contentDescription = product.name,
            placeholder = painterResource(id = fallbackPainter),
            error = painterResource(id = fallbackPainter),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = product.name,
            color = Color.White,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CategoryItem(category: CategoryData, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
            else -> R.drawable.card
        }

        Image(
            painter = painterResource(id = imageRes),
            contentDescription = category.name,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.5f)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = category.name,
            color = Color.White,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
