package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.pcbbricks.R
import com.example.pcbbricks.network.RetrofitClient
import com.example.pcbbricks.ui.home.Product
import com.example.pcbbricks.ui.theme.YellowPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryProductsScreen(
    navController: NavController,
    categoryId: String,
    categoryName: String,
    isAdmin: Boolean,
    viewModel: CategoryProductsViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(categoryId) {
        viewModel.fetchProductsByCategory(categoryId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(categoryName, fontWeight = FontWeight.Bold, color = Color.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YellowPrimary)
            )
        },
        containerColor = Color.Black
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (val currentState = state) {
                is CategoryProductsState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = YellowPrimary)
                }
                is CategoryProductsState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = currentState.message, color = Color.Red, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.fetchProductsByCategory(categoryId) }) {
                            Text("Retry")
                        }
                    }
                }
                is CategoryProductsState.Success -> {
                    if (currentState.products.isEmpty()) {
                        Text(
                            text = "No products found in this category",
                            color = Color.Gray,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(currentState.products) { product ->
                                CategoryProductItem(product = product, onClick = {
                                    val route = when (product.id) {
                                        "1" -> "cement_bricks/$isAdmin"
                                        "2" -> "zigzag_bricks/$isAdmin"
                                        "3" -> "circle_manhole_cover/$isAdmin"
                                        "4" -> "cement_ring/$isAdmin"
                                        "6" -> "transport_1_5_units/$isAdmin"
                                        "7" -> "transport_2_units/$isAdmin"
                                        "8" -> "survey_poles/$isAdmin"
                                        "10" -> "cement_sheets/$isAdmin"
                                        "11" -> "steel_rods/$isAdmin"
                                        "12" -> "cement_bags/$isAdmin"
                                        else -> "product_detail/${product.id}/$isAdmin"
                                    }
                                    navController.navigate(route)
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryProductItem(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp)
        ) {
            val imageUrl = remember(product.image) {
                val img = product.image.trim()
                if (img.isEmpty() || img == "null") {
                    null
                } else if (img.startsWith("http")) {
                    img
                } else {
                    val baseUrl = RetrofitClient.BASE_URL.trimEnd('/')
                    val cleanedImg = img.trimStart('/')
                    "$baseUrl/images/$cleanedImg"
                }
            }

            val fallbackPainter = remember(product.name) {
                when (product.name.lowercase().trim()) {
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
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = product.name,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.heightIn(min = 40.dp)
            )
        }
    }
}
