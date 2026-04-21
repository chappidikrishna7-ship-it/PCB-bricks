package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pcbbricks.ui.theme.YellowPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPaymentScreen(navController: NavController) {

    var email by remember { mutableStateOf(TextFieldValue("krishnanaidu@gmail.com")) }
    val selectedPaymentMethod = remember { mutableStateOf("bank") }

    Scaffold(
        containerColor = Color.Black, // Set background to dark
        topBar = {
            TopAppBar(
                title = { Text("Payment Details", fontWeight = FontWeight.Bold, color = Color.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YellowPrimary)
            )
        },
        bottomBar = {
            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Done", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Correctly styled TextField to match the screenshot
                TextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email", color = Color.Black.copy(alpha = 0.7f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = YellowPrimary,
                        unfocusedContainerColor = YellowPrimary,
                        disabledContainerColor = YellowPrimary,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
            }

            item {
                PaymentMethodSelector(selectedPaymentMethod)
            }

            item {
                InfoSection()
            }

            item {
                StatusGrid()
            }

            item {
                Text(
                    text = "Enter bank details manually instead (takes 1-2 business days)",
                    color = Color(0xFFE6A400), // Matching yellow/orange text color
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { /* TODO */ }
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodSelector(selectedPaymentMethod: MutableState<String>) {
    val blueColor = Color(0xFF3F51B5) // Blue color for selected bank
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PaymentMethodOption(
            text = "Card",
            icon = Icons.Default.CreditCard,
            isSelected = selectedPaymentMethod.value == "card",
            onClick = { selectedPaymentMethod.value = "card" },
            selectedColor = blueColor
        )
        PaymentMethodOption(
            text = "G-pay",
            isSelected = selectedPaymentMethod.value == "gpay",
            onClick = { selectedPaymentMethod.value = "gpay" },
            selectedColor = blueColor
        )
        PaymentMethodOption(
            text = "INDIAN bank account",
            icon = Icons.Default.AccountBalance,
            isSelected = selectedPaymentMethod.value == "bank",
            onClick = { selectedPaymentMethod.value = "bank" },
            selectedColor = blueColor
        )
    }
}

@Composable
private fun PaymentMethodOption(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    selectedColor: Color = Color.Blue
) {
    val textColor = if (isSelected) selectedColor else Color.DarkGray
    val iconColor = if (isSelected) selectedColor else Color.DarkGray

    Row(
        verticalAlignment = Alignment.CenterVertically, 
        modifier = Modifier.clickable(onClick = onClick).padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = if(isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = text,
            tint = if(isSelected) selectedColor else Color.LightGray,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        if (icon != null) {
            Icon(icon, contentDescription = text, tint = iconColor)
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text, color = textColor, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun InfoSection() {
    Column(modifier = Modifier.background(Color(0xFF1A1A1A), RoundedCornerShape(8.dp)).padding(16.dp)) {
        InfoRow("How many online payments:", "100")
        Spacer(modifier = Modifier.height(12.dp))
        InfoRow("Email", "Email address")
        Spacer(modifier = Modifier.height(12.dp))
        InfoRow("Full name", "Krishna Naidu")
        Spacer(modifier = Modifier.height(12.dp))
        InfoRow("Bank account", "Indian Bank")
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.LightGray, fontSize = 14.sp)
        Spacer(modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
    }
}

@Composable
private fun StatusGrid() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusCard("Test Institution", "", Color(0xFFF9A825), Modifier.weight(1f))
            StatusCard("Test verification", "Institution", Color.White, Modifier.weight(1f))
            StatusCard("Ownership", "Accounts", Color(0xFF388E3C), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusCard("Invalid Payment", "Accounts", Color(0xFFF9A825), Modifier.weight(1f))
            StatusCard("Down Bank", "(unscheduled)", Color.White, Modifier.weight(1f))
            StatusCard("Down Bank", "(unknown error)", Color(0xFF388E3C), Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatusCard(title: String, subtitle: String, color: Color, modifier: Modifier = Modifier) {
    val textColor = if (color == Color.White) Color.Black else Color.White
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = textColor)
            if (subtitle.isNotEmpty()) {
                Text(subtitle, fontSize = 10.sp, color = textColor.copy(alpha = 0.8f))
            }
        }
    }
}
