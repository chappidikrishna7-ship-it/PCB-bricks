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

@Composable
fun CementBricksScreen(navController: NavController, isAdmin: Boolean) {
    Scaffold(containerColor = Color.White) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White)
        ) {
            item { Breadcrumbs(navController) }
            item { ProductImage(isAdmin = isAdmin, navController = navController) } 
            item { ProductTitle() }
            item { ActionButtons(navController) }
            item { ProductDescription() }
            item { RatingAndPrice() }
            item { QualityDetailsHeader() }

            val qualityDetails = listOf(
                "Materials" to "Cement (OPC 53 grade), sand or M-sand, stone/quarry dust or fly ash, clean water; optional plasticizer & iron-oxide pigment",
                "Mix" to "Typical 1:(4-6) cement : sand/dust; add ~8-10% water to get a stiff, zero-slump mix; blend till uniformly gray with no dry pockets.",
                "Mould & compact" to "Fill moulds, vibrate/press firmly (aim strength >7.5-10 MPa), level tops, keep edges sharp; demould after initial set.",
                "Cure & quality" to "Keep wet 7-14 days, then air-dry; check size/squareness, water absorption <10-12%, and compressive strength >5-10 MPa before use."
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
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Home", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.clickable { navController.navigate("home") })
        Text(">", fontSize = 14.sp, color = Color.Gray)
        Text("Bricks", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.clickable { /* TODO */ })
        Text(">", fontSize = 14.sp, color = Color.Gray)
        Text("Poles", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.clickable { /* TODO */ })
        Text(">", fontSize = 14.sp, color = Color.Gray)
        Text("Transport", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.clickable { /* TODO */ })
    }
}

@Composable
private fun ProductImage(isAdmin: Boolean, navController: NavController) {
    Box( 
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = 8.dp, end = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Scroll Up", tint = Color.Gray)
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Scroll Down", tint = Color.Gray)
            }
            Image(
                painter = painterResource(id = R.drawable.cementbricks),
                contentDescription = "Cement Bricks",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
        }
        if (isAdmin) {
            IconButton(
                onClick = { navController.navigate("admin_edit_product/1") }, // Navigate to edit screen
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
            .padding(vertical = 8.dp)
            .background(Color(0xFFFFC107)) // Solid yellow background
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(
            onClick = {
                CartState.addItem(CartItem(name = "Cement Bricks", quantity = "1"))
                navController.navigate("cart")
            },
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)) // Orange
        ) {
            Icon(Icons.Default.AddShoppingCart, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(4.dp))
            Text("ADD TO CART", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Button(
            onClick = {
                CartState.addItem(CartItem(name = "Cement Bricks", quantity = "1"))
                navController.navigate("cart")
            },
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E)) // Deeper Orange
        ) {
            Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(4.dp))
            Text("BUY NOW", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ProductDescription() {
    val descriptionPoints = listOf(
        "The brick cost on-site is ₹20 per brick.",
        "The labour cost is ₹2.5 per brick.",
        "Transport charges depend on the delivery distance.",
        "Each brick weighs approximately 16.25 kg.",
        "The minimum order is 500 bricks.",
        "For deliveries within 5 km, the transport charge is only ₹700."
    )
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        descriptionPoints.forEach { point ->
            Text(text = point, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun RatingAndPrice() {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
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
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("₹11,760", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color.Black)
            Spacer(Modifier.width(12.dp))
            Text("₹12,000", color = Color.Gray, fontSize = 18.sp, textDecoration = TextDecoration.LineThrough)
            Spacer(Modifier.width(12.dp))
            Text("2% off", color = GreenDiscount, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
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
            Text("Quality of bricks", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
        }
    }
}

@Composable
private fun QualityDetailItem(title: String, detail: String) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Bookmark, // Using Bookmark as a stand-in for the tag icon
            contentDescription = null,
            tint = GreenDiscount,
            modifier = Modifier.size(20.dp).padding(top = 4.dp)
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
