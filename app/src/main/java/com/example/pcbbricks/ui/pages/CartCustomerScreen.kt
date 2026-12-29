package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pcbbricks.ui.theme.YellowPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCustomerScreen(navController: NavController) {
    var searchText by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cart", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        floatingActionButton = {
            if (CartState.cartItems.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { navController.navigate("payment_details") },
                    containerColor = YellowPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                ) {
                    Text(
                        text = "Proceed to Payment",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.Black)
                .padding(16.dp)
        ) {
            if (CartState.cartItems.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Your cart is empty.", fontSize = 18.sp, color = Color.Gray, textAlign = TextAlign.Center)
                    }
                }
            } else {
                // Search Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White) },
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp)),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF333333),
                                unfocusedContainerColor = Color(0xFF333333),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { /* TODO */ },
                            colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Search", color = Color.Black)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Shopping Cart Title
                item {
                    Text("Shopping cart", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("You have ${CartState.cartItems.size} item in your cart", fontSize = 14.sp, color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Cart Items
                val filteredItems = if (searchText.isBlank()) {
                    CartState.cartItems
                } else {
                    CartState.cartItems.filter { it.name.contains(searchText, ignoreCase = true) }
                }

                items(filteredItems) { item ->
                    CartListItem(item = item)
                }
            }
        }
    }
}

@Composable
private fun CartListItem(item: CartItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(item.name, fontWeight = FontWeight.SemiBold, color = Color.White)
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                IconButton(onClick = { CartState.increaseQuantity(item) }, modifier = Modifier.size(20.dp)) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Increase quantity", tint = Color.White)
                }
                IconButton(onClick = { CartState.decreaseQuantity(item) }, modifier = Modifier.size(20.dp)) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Decrease quantity", tint = Color.White)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(item.quantity, color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = { CartState.removeItem(item) }) {
                Icon(Icons.Default.Delete, contentDescription = "Remove item", tint = Color.White)
            }
        }
    }
}

