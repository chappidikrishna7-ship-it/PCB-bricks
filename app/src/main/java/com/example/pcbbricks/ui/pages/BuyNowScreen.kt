package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pcbbricks.R
import com.example.pcbbricks.ui.theme.YellowPrimary
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyNowScreen(navController: NavController, productId: String = "", productName: String = "Product", productPrice: String = "25", loadingChargeStr: String = "1.50", transportUnder80Str: String = "70.0", transportAbove80Str: String = "120.0") {

    var selectedTab by remember { mutableStateOf(0) }

    // Form states
    var transportOption by remember { mutableStateOf("factory") } // "factory" or "customer"
    var numberOfBricks by remember { mutableStateOf("500") }
    var distanceKm by remember { mutableStateOf("") }
    
    var truckNumber by remember { mutableStateOf("") }
    var driverName by remember { mutableStateOf("") }
    var driverMobile by remember { mutableStateOf("") }

    // Calculations
    val bricksCount = numberOfBricks.toIntOrNull() ?: 0
    val distance = distanceKm.toIntOrNull() ?: 0
    
    val pricePerBrick = productPrice.toDoubleOrNull() ?: 25.0
    val productCost = bricksCount * pricePerBrick

    val loadingCharge = if (transportOption == "customer") {
        (bricksCount * 1.5).toInt()
    } else {
        0
    }

    val transportCharge = if (transportOption == "factory") {
        if (distance <= 80) distance * 70 else distance * 120
    } else {
        0
    }

    val grandTotal = productCost + loadingCharge + transportCharge
    
    val formatCurrency = { amount: Int -> 
        "₹" + NumberFormat.getNumberInstance(Locale("en", "IN")).format(amount)
    }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { Text("My Cart", fontWeight = FontWeight.Bold, color = Color.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YellowPrimary)
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, Color.DarkGray, RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatCurrency(grandTotal.toInt()),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Button(
                    onClick = { navController.navigate("payment_details") },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary)
                ) {
                    Text("Place order", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
        ) {
            TabRow(selectedTabIndex = selectedTab, containerColor = Color.Black, divider = { HorizontalDivider(color = Color.DarkGray) }) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = buildAnnotatedString {
                                append("Buy now ")
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = if (selectedTab == 0) YellowPrimary else Color.Gray)) {
                                    append("(1)")
                                }
                            },
                            color = if (selectedTab == 0) YellowPrimary else Color.Gray,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { navController.navigate("cart") },
                    text = {
                        Text(
                            "Add To Cart",
                            color = if (selectedTab == 1) YellowPrimary else Color.Gray,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                )
            }

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                DeliveryAddress()
                Spacer(modifier = Modifier.height(16.dp))
                ProductCard(productName = productName, productPrice = productPrice)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Number of Bricks Input
                OutlinedTextField(
                    value = numberOfBricks,
                    onValueChange = { numberOfBricks = it },
                    label = { Text("Number of Bricks") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = YellowPrimary,
                        focusedLabelColor = YellowPrimary,
                        unfocusedLabelColor = Color.Gray,
                        unfocusedBorderColor = Color.DarkGray
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Transport Responsibility Section
                Text("Transport Responsibility", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    border = BorderStroke(1.dp, Color.DarkGray)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { transportOption = "customer" }) {
                            RadioButton(
                                selected = transportOption == "customer",
                                onClick = { transportOption = "customer" },
                                colors = RadioButtonDefaults.colors(selectedColor = YellowPrimary, unselectedColor = Color.Gray)
                            )
                            Text("Customer Will Send Truck", color = Color.White)
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { transportOption = "factory" }) {
                            RadioButton(
                                selected = transportOption == "factory",
                                onClick = { transportOption = "factory" },
                                colors = RadioButtonDefaults.colors(selectedColor = YellowPrimary, unselectedColor = Color.Gray)
                            )
                            Text("Factory Will Arrange Transport", color = Color.White)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Conditional Fields
                if (transportOption == "customer") {
                    OutlinedTextField(
                        value = truckNumber,
                        onValueChange = { truckNumber = it },
                        label = { Text("Truck Number") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = YellowPrimary, focusedLabelColor = YellowPrimary, unfocusedLabelColor = Color.Gray, unfocusedBorderColor = Color.DarkGray)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = driverName,
                        onValueChange = { driverName = it },
                        label = { Text("Driver Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = YellowPrimary, focusedLabelColor = YellowPrimary, unfocusedLabelColor = Color.Gray, unfocusedBorderColor = Color.DarkGray)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = driverMobile,
                        onValueChange = { driverMobile = it },
                        label = { Text("Driver Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = YellowPrimary, focusedLabelColor = YellowPrimary, unfocusedLabelColor = Color.Gray, unfocusedBorderColor = Color.DarkGray)
                    )
                } else {
                    OutlinedTextField(
                        value = distanceKm,
                        onValueChange = { distanceKm = it },
                        label = { Text("Delivery Distance (in KM)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = YellowPrimary, focusedLabelColor = YellowPrimary, unfocusedLabelColor = Color.Gray, unfocusedBorderColor = Color.DarkGray)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Order Summary
                Text("Order Summary", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    border = BorderStroke(1.dp, Color.DarkGray)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Product Cost ($bricksCount × ₹$productPrice)", color = Color.LightGray)
                            Text(formatCurrency(productCost.toInt()), fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        if (transportOption == "customer") {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Loading Charge ($bricksCount × ₹1.50)", color = Color.LightGray)
                                Text(formatCurrency(loadingCharge), fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        } else {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Transport Charge ($distance KM)", color = Color.LightGray)
                                Text(formatCurrency(transportCharge), fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Grand Total", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                            Text(formatCurrency(grandTotal.toInt()), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = YellowPrimary)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
private fun DeliveryAddress() {
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("Krishna...") }
    var pincode by remember { mutableStateOf("63865") }
    var address by remember { mutableStateOf("S4B, New Gandhi puram Fifth cross...") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Change Address") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(value = pincode, onValueChange = { pincode = it }, label = { Text("Pincode") }, singleLine = true)
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Full Address") })
                }
            },
            confirmButton = {
                Button(onClick = { showDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary)) {
                    Text("Save", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel", color = YellowPrimary)
                }
            },
            containerColor = Color(0xFF1E1E1E),
            titleContentColor = Color.White,
            textContentColor = Color.White
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color.DarkGray),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Delivery to : $name, $pincode", fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(address, color = Color.Gray, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = { showDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = YellowPrimary),
                border = BorderStroke(1.dp, YellowPrimary)
            ) {
                Text("Change")
            }
        }
    }
}

@Composable
private fun ProductCard(productName: String, productPrice: String) {
    Column {
        Row(verticalAlignment = Alignment.Top) {
            Image(
                painter = painterResource(id = R.drawable.cementbricks),
                contentDescription = "Cement Bricks",
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(productName, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color.White)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    (1..5).forEach { 
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = YellowPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("(100)", color = Color.Gray, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("$productPrice per item", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                Text(
                    buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)) {
                            append("Per Load")
                        }
                    }
                )
                Text("Upto 5 kmph range", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("EXPRESS 1 day delivery", color = Color(0xFF4CAF50), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.DarkGray, RoundedCornerShape(8.dp))
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionButton(icon = Icons.Filled.DeleteOutline, text = "Remove")
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(Color.DarkGray)
            )
            ActionButton(icon = Icons.Filled.BookmarkBorder, text = "Save")
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(Color.DarkGray)
            )
            ActionButton(icon = Icons.Default.ShoppingCart, text = "Buy this now")
        }
    }
}

@Composable
private fun ActionButton(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.padding(horizontal = 4.dp).clickable { /* TODO */ }
    ) {
        Icon(icon, contentDescription = text, tint = Color.Gray, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(2.dp))
        Text(text, color = Color.Gray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}




