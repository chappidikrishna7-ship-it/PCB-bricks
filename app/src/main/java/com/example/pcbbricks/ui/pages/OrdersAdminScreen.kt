package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
fun OrdersAdminScreen(navController: NavController, viewModel: OrdersViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchAdminOrders()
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
                Text("All Orders", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.Black,
                contentColor = Color.White
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = false,
                    onClick = { navController.navigate("admin_home") },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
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
                    selected = true,
                    onClick = { },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = YellowPrimary,
                        selectedTextColor = YellowPrimary,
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
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize().background(Color.Black)) {
            when (val currentState = state) {
                is OrdersState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = YellowPrimary)
                }
                is OrdersState.Error -> {
                    Text(text = currentState.message, color = Color.Red, modifier = Modifier.align(Alignment.Center))
                }
                is OrdersState.Success -> {
                    if (currentState.orders.isEmpty()) {
                        Text(text = "No orders found", color = Color.White, modifier = Modifier.align(Alignment.Center))
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(currentState.orders) { order ->
                                OrderItemCard(
                                    order = order,
                                    onClick = {
                                        navController.navigate("admin_order_status/${order.id}")
                                    },
                                    onAccept = {
                                        viewModel.updateOrderStatus(order.id, "confirmed")
                                    },
                                    onReject = {
                                        viewModel.updateOrderStatus(order.id, "rejected")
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
    onClick: () -> Unit,
    onAccept: () -> Unit = {},
    onReject: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column {
            Row(
                modifier = Modifier.padding(12.dp),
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
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(order.order_number ?: "#${order.id}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    Text(order.customer_name ?: "Unknown Customer", color = Color.LightGray, fontSize = 12.sp)
                    Text(order.product_name, fontSize = 14.sp, color = Color.White)
                    Text("Qty: ${order.quantity}", color = Color.LightGray, fontSize = 12.sp)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("₹${order.total_amount ?: order.total_price ?: "0"}", fontWeight = FontWeight.Bold, color = YellowPrimary)
                    Text(
                        order.status.uppercase(),
                        color = when(order.status.lowercase()) {
                            "pending" -> Color.Blue
                            "confirmed" -> Color(0xFF4CAF50)
                            "rejected" -> Color.Red
                            "delivered" -> Color.Gray
                            else -> Color.Gray
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (order.status.lowercase() == "pending") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onReject,
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                    ) {
                        Text("Reject", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) {
                        Text("Accept", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
