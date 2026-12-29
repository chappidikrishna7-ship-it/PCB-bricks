package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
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
import androidx.navigation.NavController
import com.example.pcbbricks.R
import com.example.pcbbricks.ui.theme.GreenDiscount
import com.example.pcbbricks.ui.theme.YellowPrimary
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOrderStatusScreen(navController: NavController, orderId: String = "") {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (orderId.isNotEmpty()) "Order status #$orderId" else "Order Status", fontWeight = FontWeight.Bold, color = Color.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YellowPrimary)
            )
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
        },
        containerColor = Color.Black
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.Black)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { StatusTimeline() }
            item { OrderItems() }
            item { DeliveryDetails() }
            item { OrderSummary() }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item {
                Button(
                    onClick = { /* TODO: Handle order cancellation */ },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Canceled Order", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun OrderHeader(navController: NavController) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Home", color = Color.Gray, fontSize = 12.sp)
            Text(" > ", color = Color.Gray, fontSize = 12.sp)
            Text("Orders", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Order", fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Button(
                onClick = { /* TODO */ },
                colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Track Order", tint = Color.Black)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Track order", color = Color.Black, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Order date: Dec 28, 2025", fontSize = 12.sp, color = Color.Gray)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.CheckCircle, contentDescription = "Estimated Delivery", tint = GreenDiscount, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Estimated delivery: Jan 02, 2026", fontSize = 12.sp, color = GreenDiscount)
        }
    }
}

@Composable
private fun StatusTimeline() {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusStep(title = "Order Confirmed", date = "Wed, 11th Jan", isCompleted = true, modifier = Modifier.weight(1f))
            StatusDivider(modifier = Modifier.weight(0.5f))
            StatusStep(title = "Shipped", date = "Wed, 11th Jan", isCompleted = false, modifier = Modifier.weight(1f))
            StatusDivider(modifier = Modifier.weight(0.5f))
            StatusStep(title = "Out For Delivery", date = "Wed, 11th Jan", isCompleted = false, modifier = Modifier.weight(1f))
            StatusDivider(modifier = Modifier.weight(0.5f))
            StatusStep(title = "Delivered", date = "Expected by, Mon 16th", isCompleted = false, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatusStep(title: String, date: String, isCompleted: Boolean, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(title, fontSize = 10.sp, fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Normal, color = if (isCompleted) GreenDiscount else Color.Gray, textAlign = TextAlign.Center, lineHeight = 12.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Icon(
            if (isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = title,
            tint = if (isCompleted) GreenDiscount else Color.LightGray,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(date, fontSize = 10.sp, color = Color.Gray, textAlign = TextAlign.Center, lineHeight = 12.sp)
    }
}

@Composable
private fun StatusDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(1.dp)
            .background(Color.LightGray)
            .offset(y = (-12).dp) // Adjust to align with the middle of the icon
    )
}

@Composable
private fun OrderItems() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OrderItem(R.drawable.cementbricks, "Cement Bricks load", "500 bricks | 1 load", "11,760", "1")
        OrderItem(R.drawable.units1_5, "1.5 units(Transport)", "M-sand | Quarry | 1 load", "5,010", "1")
        OrderItem(R.drawable.cementsheets, "Cement sheets(12 feet)", "White color | 100 peaces | 120FeetD", "8,500", "10")
    }
}

@Composable
private fun OrderItem(imageRes: Int, title: String, details: String, price: String, qty: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
            Text(details, color = Color.LightGray, fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("Ã¢â€šÂ¹$price", fontWeight = FontWeight.Bold, color = Color.White)
            Text("Qty: $qty", color = Color.LightGray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun DeliveryDetails() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Delivery", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Address", color = Color.LightGray, fontSize = 12.sp)
        Text("VKR Puram (Veerakaverirajupuram) in Nagari Mandal, Chittoor District, Andhra Pradesh, PIN 517590", fontSize = 12.sp, lineHeight = 16.sp, color = Color.White)
    }
}

@Composable
private fun OrderSummary() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Order Summary", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        SummaryRow("Amount", "25,270")
        SummaryRow("Discount", "(0%) - 660")
        SummaryRow("Delivery", "Calculated by kilometers")
        SummaryRow("Tax", "%")
        Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color.DarkGray)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Total", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            Text("26,533", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = YellowPrimary)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = Color.LightGray)
        Text(value, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
    }
}
