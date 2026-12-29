package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pcbbricks.model.OrderData
import com.example.pcbbricks.ui.orders.OrdersState
import com.example.pcbbricks.ui.orders.OrdersViewModel
import com.example.pcbbricks.ui.theme.YellowPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(navController: NavController, viewModel: OrdersViewModel = viewModel()) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchCustomerOrders(context)
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(YellowPrimary)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                }
                Text("My Orders", color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize().background(Color.Black)) {
            when (val currentState = state) {
                is OrdersState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = YellowPrimary)
                }
                is OrdersState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = currentState.message, color = Color.Red)
                        Button(onClick = { viewModel.fetchCustomerOrders(context) }) {
                            Text("Retry")
                        }
                    }
                }
                is OrdersState.Success -> {
                    if (currentState.orders.isEmpty()) {
                        Text(text = "You haven't placed any orders yet.", color = Color.White, modifier = Modifier.align(Alignment.Center))
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(currentState.orders) { order ->
                                OrderItemCard(
                                    order = order,
                                    onClick = {
                                        // Navigate to order details if needed
                                        // navController.navigate("order_status/${order.id}")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderItemCard(
    order: OrderData,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val imageRes = when (order.product_name.lowercase()) {
                "cement bricks" -> com.example.pcbbricks.R.drawable.cementbricks
                "zig zag brick" -> com.example.pcbbricks.R.drawable.zigzagbrick
                "circle cement manhole cover" -> com.example.pcbbricks.R.drawable.circularcementmanholecover
                "cement ring size:2.5,3,3,4" -> com.example.pcbbricks.R.drawable.cementring
                "1.5 units" -> com.example.pcbbricks.R.drawable.units1_5
                "2 units" -> com.example.pcbbricks.R.drawable.units2
                "survey poles" -> com.example.pcbbricks.R.drawable.surveypoles
                "cement sheets" -> com.example.pcbbricks.R.drawable.cementsheets
                "steel" -> com.example.pcbbricks.R.drawable.steelrods
                "cement" -> com.example.pcbbricks.R.drawable.cementbag
                else -> com.example.pcbbricks.R.drawable.card
            }

            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = imageRes),
                contentDescription = order.product_name,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Order #${order.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
                Text(
                    text = order.product_name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = "Qty: ${order.quantity}",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹${order.total_price ?: "0"}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Text(
                    text = order.status.replaceFirstChar { it.uppercase() },
                    color = when(order.status.lowercase()) {
                        "pending" -> Color(0xFFFFA000)
                        "confirmed" -> Color(0xFF4CAF50)
                        "shipped" -> Color(0xFF2196F3)
                        "delivered" -> Color(0xFF757575)
                        else -> Color.Gray
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
