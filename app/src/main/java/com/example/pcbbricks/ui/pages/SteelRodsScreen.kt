package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pcbbricks.R
import com.example.pcbbricks.ui.theme.GreenDiscount
import com.example.pcbbricks.ui.theme.YellowPrimary

@Composable
fun SteelRodsScreen(navController: NavController, isAdmin: Boolean) {

    var selectedSize by remember { mutableStateOf("12") }

    val priceMap = mapOf(
        "6" to 30,
        "8" to 45,
        "10" to 55,
        "12" to 60,
        "16" to 75
    )

    val currentPrice = priceMap[selectedSize] ?: 60
    val originalPrice = (currentPrice / (1 - 0.11)).toInt() // Calculate original price from discount

    Scaffold(containerColor = Color.White) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item { Breadcrumbs(navController) }
            item { ProductImage(isAdmin, navController) }
            item { ProductTitle() }
            item { ActionButtons(navController, selectedSize) }
            item { ProductDescription() }
            item { RatingAndReviews() }
            item { SizeSelection(selectedSize) { selectedSize = it } }
            item { PriceDetails(currentPrice, originalPrice) }
            item { QualityDetailsHeader() }
            item { QualityDetails() }
        }
    }
}

@Composable
private fun Breadcrumbs(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Home", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.clickable { navController.navigate("home") })
            Text(" > ", fontSize = 14.sp, color = Color.Gray)
            Text("Bricks", fontSize = 14.sp, color = Color.Gray)
            Text(" > ", fontSize = 14.sp, color = Color.Gray)
            Text("Poles", fontSize = 14.sp, color = Color.Gray)
            Text(" > ", fontSize = 14.sp, color = Color.Gray)
            Text("Transport", fontSize = 14.sp, color = Color.Gray)
        }
        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.Gray)
    }
}

@Composable
private fun ProductImage(isAdmin: Boolean, navController: NavController) {
    Box(modifier = Modifier.height(300.dp)) {
        Image(
            painter = painterResource(id = R.drawable.steelrods),
            contentDescription = "Steel Rods",
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
        if (isAdmin) {
            IconButton(
                onClick = { navController.navigate("admin_edit_product/11") },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Product",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun ProductTitle() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(YellowPrimary)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "PADMAVATHI CEMENT BRICKS",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "More Info", tint = Color.Black)
    }
}

@Composable
private fun ActionButtons(navController: NavController, selectedSize: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(
            onClick = {
                CartState.addItem(CartItem(name = "Steel Rods - $selectedSize mm", quantity = "1"))
                navController.navigate("cart")
            },
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary)
        ) {
            Icon(Icons.Default.AddShoppingCart, contentDescription = null, tint = Color.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text("ADD TO CART", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Button(
            onClick = { 
                CartState.addItem(CartItem(name = "Steel Rods - $selectedSize mm", quantity = "1"))
                navController.navigate("cart")
            },
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E))
        ) {
            Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("BUY NOW", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ProductDescription() {
    Text(
        text = "Our plant supplies steel rods in various sizes (6 mm, 8 mm, 10 mm, 12 mm, and 16 mm), and all measurements are calculated in kilograms.",
        modifier = Modifier.padding(horizontal = 16.dp),
        fontSize = 13.sp,
        color = Color.DarkGray,
        lineHeight = 20.sp
    )
}

@Composable
private fun RatingAndReviews() {
    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .background(GreenDiscount, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("4.2", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(2.dp))
                Icon(Icons.Default.Star, contentDescription = "Rating", tint = Color.White, modifier = Modifier.size(12.dp))
            }
        }
        Spacer(Modifier.width(8.dp))
        Text("162 Ratings & 22 Reviews", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
private fun SizeSelection(selectedSize: String, onSizeSelected: (String) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text("Size", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf("6", "8", "10", "12", "16").forEach { size ->
                val isSelected = selectedSize == size
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) YellowPrimary else Color.LightGray.copy(alpha = 0.5f)
                        )
                        .clickable { onSizeSelected(size) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = size,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceDetails(currentPrice: Int, originalPrice: Int) {
    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("₹$currentPrice", fontWeight = FontWeight.Bold, fontSize = 28.sp, color = Color.Black)
        Spacer(Modifier.width(12.dp))
        Text("₹$originalPrice", color = Color.Gray, fontSize = 20.sp, textDecoration = TextDecoration.LineThrough)
        Spacer(Modifier.width(12.dp))
        Text("11% off", color = GreenDiscount, fontWeight = FontWeight.Bold, fontSize = 20.sp)
    }
}


@Composable
private fun QualityDetailsHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .shadow(2.dp, RoundedCornerShape(8.dp))
                .background(Color.White)
                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                .padding(horizontal = 24.dp, vertical = 8.dp),
        ) {
            Text("Quality of steel", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
        }
    }
}

@Composable
private fun QualityDetails() {
    val qualityDetails = listOf(
        "Iron rods are made mainly of carbon steel containing iron, carbon, and small amounts of manganese and silicon.",
        "They have high tensile strength ranging from 415-600 MPa, providing strong reinforcement in concrete.",
        "Manufactured by heating steel billets, rolling them into rods, and thermomechanically treating (TMT) for added strength.",
        "They are highly durable, corrosion-resistant, and can last 50-100 years in concrete structures."
    )
    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
        qualityDetails.forEach { detail ->
            SteelQualityDetailItem(detail = detail)
        }
    }
}

@Composable
private fun SteelQualityDetailItem(detail: String) {
    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Default.Bookmark, // Using Bookmark as a stand-in for the tag icon
            contentDescription = null,
            tint = GreenDiscount,
            modifier = Modifier
                .size(20.dp)
                .padding(top = 4.dp)
        )
        Text(
            text = detail,
            fontSize = 13.sp,
            color = Color.DarkGray,
            lineHeight = 20.sp
        )
    }
}
