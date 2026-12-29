package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.pcbbricks.R
import com.example.pcbbricks.model.ProductDetailData
import com.example.pcbbricks.network.RetrofitClient
import com.example.pcbbricks.ui.home.ProductDetailState
import com.example.pcbbricks.ui.home.ProductDetailViewModel
import com.example.pcbbricks.ui.theme.GreenDiscount
import com.example.pcbbricks.ui.theme.YellowPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    navController: NavController,
    productId: String,
    isAdmin: Boolean,
    viewModel: ProductDetailViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(productId) {
        viewModel.fetchProductDetails(productId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Details", fontWeight = FontWeight.Bold, color = Color.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                actions = {
                    if (isAdmin) {
                        IconButton(onClick = { navController.navigate("admin_edit_product/$productId") }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Black)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YellowPrimary)
            )
        },
        containerColor = Color.Black
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (val currentState = state) {
                is ProductDetailState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = YellowPrimary)
                }
                is ProductDetailState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = currentState.message, color = Color.Red)
                        Button(onClick = { viewModel.fetchProductDetails(productId) }) {
                            Text("Retry")
                        }
                    }
                }
                is ProductDetailState.Success -> {
                    ProductContent(currentState.product, navController, isAdmin)
                }
            }
        }
    }
}

@Composable
private fun ProductContent(product: ProductDetailData, navController: NavController, isAdmin: Boolean) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val imageUrl = remember(product.image) {
                val img = product.image?.trim()
                if (img.isNullOrEmpty() || img == "null") {
                    null
                } else if (img.startsWith("http")) {
                    img
                } else {
                    // Robust URL construction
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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A1A1A)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = product.name,
                    placeholder = painterResource(id = fallbackPainter),
                    error = painterResource(id = fallbackPainter),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        item {
            Text(
                text = product.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        item {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "₹${product.final_price}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                if (product.discount > 0) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "₹${product.price}",
                        fontSize = 18.sp,
                        color = Color.Gray,
                        textDecoration = TextDecoration.LineThrough
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${product.discount}% off",
                        fontSize = 18.sp,
                        color = GreenDiscount,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (!product.description.isNullOrEmpty()) {
            item {
                Text(
                    text = "Description",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = product.description,
                    fontSize = 14.sp,
                    color = Color.LightGray,
                    lineHeight = 20.sp
                )
            }
        }

        if (!product.districts.isNullOrEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = YellowPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Delivery Available in:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.districts,
                    fontSize = 14.sp,
                    color = Color.LightGray,
                    modifier = Modifier.padding(start = 32.dp)
                )
            }
        }

        if (!isAdmin) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { 
                            CartState.addItem(CartItem(product.name, "1"))
                            navController.navigate("cart")
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ADD TO CART", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { 
                            navController.navigate("buy_now/${product.id}/${product.name}/${product.price}/${product.loading_charge}/${product.transport_under_80}/${product.transport_above_80}")
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E))
                    ) {
                        Icon(Icons.Default.FlashOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("BUY NOW", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

