package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentDetailsScreen(navController: NavController) {
    var name by remember { mutableStateOf("krishna") }
    var mobile by remember { mutableStateOf("888****801") }
    var month by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var qrCode by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("INDIA") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var zip by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    Scaffold(
        bottomBar = {
            Button(
                onClick = { navController.navigate("payment_qr_code") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Pay", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Payment Method Header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Payment Method", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.weight(1f))
                        // Placeholder for payment icons
                        Text("💳 🅿️", fontSize = 24.sp)
                    }
                }
            }

            // Payment Details
            item { Text("Payment Details", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            item { PaymentTextField(value = name, onValueChange = { name = it }, label = "Name") }
            item { PaymentTextField(value = mobile, onValueChange = { mobile = it }, label = "Mobile number") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) { PaymentDropDown(value = month, onValueChange = { month = it }, label = "Month") }
                    Box(modifier = Modifier.weight(1f)) { PaymentDropDown(value = year, onValueChange = { year = it }, label = "Year") }
                }
            }
            item { PaymentTextField(value = qrCode, onValueChange = { qrCode = it }, label = "QR Code", trailingIcon = { Icon(Icons.Default.VisibilityOff, contentDescription = null) }) }

            // Billing Address
            item { Text("Billing address", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            item { PaymentDropDown(value = country, onValueChange = { country = it }, label = "Country") }
            item { PaymentTextField(value = address, onValueChange = { address = it }, label = "Address") }
            item { PaymentTextField(value = city, onValueChange = { city = it }, label = "City") }
            item { PaymentTextField(value = state, onValueChange = { state = it }, label = "State") }
            item { PaymentTextField(value = zip, onValueChange = { zip = it }, label = "ZIP CODE") }

            // Contact Information
            item { Text("Contact information", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            item { PaymentTextField(value = email, onValueChange = { email = it }, label = "Email") }
            item { PaymentTextField(value = phone, onValueChange = { phone = it }, label = "Phone") }
        }
    }
}

@Composable
private fun PaymentTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.LightGray,
            unfocusedBorderColor = Color.LightGray
        ),
        trailingIcon = trailingIcon
    )
}

@Composable
private fun PaymentDropDown(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.LightGray,
            unfocusedBorderColor = Color.LightGray
        ),
        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) }
    )
}
