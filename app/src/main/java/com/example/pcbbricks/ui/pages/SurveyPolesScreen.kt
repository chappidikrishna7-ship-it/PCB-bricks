package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pcbbricks.R
import com.example.pcbbricks.ui.theme.GreenDiscount
import com.example.pcbbricks.ui.theme.YellowBackground
import com.example.pcbbricks.ui.theme.YellowPrimary

@Composable
fun SurveyPolesScreen(navController: NavController, isAdmin: Boolean) {
    Scaffold(containerColor = Color.White) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White)
        ) {
            item { Breadcrumbs(navController) }
            item { ProductImage(isAdmin, navController) }
            item { ProductTitle() }
            item { ActionButtons(navController) }
            item { ProductDescription() }
            item { RatingAndPrice() }
            item { QualityDetailsHeader() }

            val qualityDetails = listOf(
                "Material" to "Pre-stressed concrete for high strength.",
                "Reinforcement" to "High-tensile steel wires for durability.",
                "Sizes" to "Available in various lengths and cross-sections.",
                "Lifespan" to "Designed to last for decades with minimal maintenance."
            )
            items(qualityDetails) { (title, detail) ->
                QualityDetailItem(title = title, detail = detail)
            }
        }
    }
}

@Composable
private fun Breadcrumbs(navController: NavController) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Home", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.clickable { navController.navigate("home") })
        Text(" > ", fontSize = 14.sp, color = Color.Gray)
        Text("Poles", fontSize = 14.sp, color = Color.Black, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProductImage(isAdmin: Boolean, navController: NavController) {
    Box(modifier = Modifier.height(300.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Scroll Up", tint = Color.Gray)
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Scroll Down", tint = Color.Gray)
            }
            Image(
                painter = painterResource(id = R.drawable.surveypoles),
                contentDescription = "Survey Poles",
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxSize()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
        }
        if (isAdmin) {
            IconButton(
                onClick = { navController.navigate("admin_edit_product/8") },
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(YellowBackground)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "PADMAVATHI CEMENT BRICKS",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun ActionButtons(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(
            onClick = {
                CartState.addItem(CartItem(name = "Survey Poles", quantity = "1"))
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
                CartState.addItem(CartItem(name = "Survey Poles", quantity = "1"))
                navController.navigate("cart")
            },
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E)) // Orange
        ) {
            Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("BUY NOW", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ProductDescription() {
    val description = "High-quality pre-stressed cement survey poles, ideal for land surveying, fencing, and other boundary marking applications. Our poles are manufactured for maximum strength and longevity."
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = description,
            fontSize = 13.sp,
            color = Color.DarkGray,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun RatingAndPrice() {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .background(GreenDiscount, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("4.5", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(Icons.Default.Star, contentDescription = "Rating", tint = Color.White, modifier = Modifier.size(12.dp))
                }
            }
            Spacer(Modifier.width(8.dp))
            Text("190 Ratings & 30 Reviews", color = Color.Gray, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("₹280", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color.Black)
            Spacer(Modifier.width(12.dp))
            Text("₹300", color = Color.Gray, fontSize = 18.sp, textDecoration = TextDecoration.LineThrough)
            Spacer(Modifier.width(12.dp))
            Text("6% off", color = GreenDiscount, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
private fun QualityDetailsHeader() {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .shadow(2.dp, RoundedCornerShape(8.dp))
                .background(Color.White)
                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Quality of Poles", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun QualityDetailItem(title: String, detail: String) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Bookmark,
            contentDescription = null,
            tint = GreenDiscount,
            modifier = Modifier
                .size(20.dp)
                .padding(top = 4.dp)
        )
        Text(
            text = buildAnnotatedString {
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = Color.Black)) {
                    append("$title: ")
                }
                append(detail)
            },
            fontSize = 13.sp,
            color = Color.DarkGray,
            lineHeight = 20.sp
        )
    }
}
