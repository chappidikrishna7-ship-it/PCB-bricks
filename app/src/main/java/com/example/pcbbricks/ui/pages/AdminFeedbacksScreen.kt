package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.navigation.NavController
import com.example.pcbbricks.R
import com.example.pcbbricks.ui.theme.YellowPrimary
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.ArrowBack

data class Feedback(
    val name: String,
    val time: String,
    val review: String,
    val rating: Int,
    val imageRes: Int 
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminFeedbacksScreen(navController: NavController) {
    val initialFeedbacks = listOf(
        Feedback("Naidu", "3 hours ago", "I've used other bricks, but this one is the best brick. The Quality and strength and usability are really amazing.", 5, R.drawable.naidu),
        Feedback("Ashwin", "3 days ago", "The quality of the brick is top-notch, and I have now organized the better way to construct a house.", 5, R.drawable.ashwin),
        Feedback("Pranav", "1 month ago", "This brick exceeded my expectations! The components are versatile and the strong combination is much easier for the construction.", 5, R.drawable.pranav),
        Feedback("Vijay", "one week ago", "Perfect for quick construction! The strength of the brick is very strong and work is going fastly.", 5, R.drawable.vijay),
        Feedback("Dhanush", "2 months ago", "I mis-used this bricks and I was surprised. I have completed my house fastly, it is an lengthy brick.", 5, R.drawable.dhanush),
        Feedback("Sri Ram", "15 minutes ago", "Amazing bricks! The strength is unbelievable, I have ordered more than 10 loads of cement bricks for my house, good product.", 5, R.drawable.sriram),
        Feedback("Jagagan", "3 months ago", "The strength is unbelievable. I have ordered more than 12 loads of cement bricks for my home, good product.", 5, R.drawable.jagagan)
    )

    var feedbacks by remember { mutableStateOf(initialFeedbacks) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Feedbacks", fontWeight = FontWeight.Bold, color = Color.Black) },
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
                .padding(horizontal = 16.dp)
        ) {
            item {
                Text(
                    text = "What They Say After Using Our Product",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    color = Color.White,
                    modifier = Modifier.padding(top = 16.dp, bottom = 16.dp)
                )
            }
            itemsIndexed(feedbacks, key = { _, item -> item.name + item.time }) { index, feedback ->
                FeedbackCard(feedback) {
                    // When delete is clicked, update the list
                    feedbacks = feedbacks.toMutableList().also { it.removeAt(index) }
                }
                if (index < feedbacks.lastIndex) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = Color.LightGray.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun FeedbackCard(feedback: Feedback, onDelete: () -> Unit) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = feedback.imageRes),
                contentDescription = feedback.name,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = feedback.name, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = feedback.time, color = Color.LightGray, fontSize = 12.sp)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Feedback", tint = Color.LightGray)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            (1..5).forEach { _ ->
                Icon(Icons.Default.Star, contentDescription = "Star", tint = YellowPrimary)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = feedback.review,
            fontSize = 14.sp,
            color = Color.LightGray,
            lineHeight = 20.sp
        )
    }
}
