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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.navigation.NavController
import com.example.pcbbricks.R
import com.example.pcbbricks.ui.theme.YellowPrimary

// CORRECT IMPORT FOR SINGLE SOURCE OF TRUTH
import com.example.pcbbricks.ui.home.Product
import com.example.pcbbricks.ui.home.ProductRepository
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import com.example.pcbbricks.ui.home.HomeViewModel
import com.example.pcbbricks.ui.home.HomeState
import com.example.pcbbricks.model.CategoryData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomePage(navController: NavController, viewModel: HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val homeState by viewModel.homeState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    androidx.compose.runtime.LaunchedEffect(Unit) {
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
                    onClick = { navController.navigate("category_products/1/General/true") },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color.Transparent
                    )
                )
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
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Account") },
                    label = { Text("Account") },
                    selected = false,
                    onClick = { navController.navigate("admin_profile") },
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
                // Stabilized Header (Always index 0)
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        TopAppBar(navController)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (!currentState.isSearching) {
                            AddressBar()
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
                            Text("Quick Stats", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                DashboardCard(
                                    title = "Stock Status", 
                                    icon = Icons.Default.Inventory, 
                                    count = "Good", 
                                    modifier = Modifier.weight(1f).clickable { navController.navigate("admin_stock") }
                                )
                                DashboardCard(
                                    title = "Transport", 
                                    icon = Icons.Default.LocalShipping, 
                                    count = "Quarry", 
                                    modifier = Modifier.weight(1f).clickable { navController.navigate("admin_transport") }
                                )
                                DashboardCard(
                                    title = "Total Orders", 
                                    icon = Icons.Default.ListAlt, 
                                    count = "24", 
                                    modifier = Modifier.weight(1f).clickable { navController.navigate("orders_admin") }
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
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
                                navController.navigate("category_products/${category.id}/${category.name}/true")
                            })
                        }
                    }

                    // Search Results: Products
                    if (currentState.filteredProducts.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text("Products", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                        }
                        items(currentState.filteredProducts, key = { it.id }) { product ->
                            val navigateToDetails = {
                                navController.navigate("product_detail/${product.id}/true")
                            }
                            ProductItem(
                                product = product,
                                onProductClick = navigateToDetails,
                                onEditClick = navigateToDetails,
                                onDeleteClick = { viewModel.deleteProduct(product.id) }
                            )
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
                        val navigateToDetails = {
                            navController.navigate("product_detail/${product.id}/true")
                        }
                        ProductItem(
                            product = product,
                            onProductClick = navigateToDetails,
                            onEditClick = navigateToDetails,
                            onDeleteClick = { viewModel.deleteProduct(product.id) }
                        )
                    }
                    item {
                        AddProductItem(onClick = { navController.navigate("add_product") })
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
                        Text(text = currentState.message, color = Color.Red)
                    }
                }
            }
        }
    }
}


@Composable
private fun TopAppBar(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(YellowPrimary),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Home, contentDescription = "Home Icon", tint = Color.Black)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Icon(
                Icons.Filled.CreditCard, 
                contentDescription = "Payment", 
                tint = Color.White,
                modifier = Modifier.clickable { navController.navigate("admin_payment") }
            )
            Icon(
                Icons.Filled.LocalShipping, 
                contentDescription = "Transport", 
                tint = Color.White,
                modifier = Modifier.clickable { navController.navigate("admin_transport") }
            )
            Image(
                painter = painterResource(id = R.drawable.profile_placeholder),
                contentDescription = "Profile",
                modifier = Modifier
                    .size(28.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .clickable { navController.navigate("admin_profile") },
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun AddressBar() {
    Text(
        text = "Home : 1-189 Nagri, chittour, Andhra pradesh >",
        color = Color.White,
        fontSize = 12.sp,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(query: String, onQueryChange: (String) -> Unit, navController: NavController) {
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
                    contentDescription = "Orders Icon",
                    tint = Color.White,
                    modifier = Modifier.clickable { navController.navigate("orders_admin") }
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
private fun ProductItem(
    product: Product,
    onProductClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clickable(onClick = onProductClick)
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

            coil.compose.AsyncImage(
                model = imageUrl,
                contentDescription = product.name,
                placeholder = painterResource(id = fallbackPainter),
                error = painterResource(id = fallbackPainter),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Row(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Product",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Product",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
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
private fun DashboardCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, count: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = YellowPrimary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(count, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(title, color = Color.Gray, fontSize = 12.sp)
        }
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

@Composable
private fun AddProductItem(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.DarkGray),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Product",
                tint = Color.White,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Add Product",
            color = Color.White,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}
