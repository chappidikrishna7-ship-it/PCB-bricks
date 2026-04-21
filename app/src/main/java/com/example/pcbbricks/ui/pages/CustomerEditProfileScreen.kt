package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pcbbricks.R
import com.example.pcbbricks.ui.theme.YellowPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerEditProfileScreen(navController: NavController) {

    var username by remember { mutableStateOf(TextFieldValue("krishna Naidu")) }
    var email by remember { mutableStateOf(TextFieldValue("krishnanaidu@gmail.com")) }
    var phone by remember { mutableStateOf(TextFieldValue("8585***901")) }
    var password by remember { mutableStateOf(TextFieldValue("evfTbyVVCd")) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", fontWeight = FontWeight.Bold, color = Color.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: Implement Share Action */ }) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YellowPrimary)
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Image(
                painter = painterResource(id = R.drawable.profile_placeholder),
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Change Picture", fontWeight = FontWeight.SemiBold, color = Color.Black, modifier = Modifier.clickable { /* TODO */ })

            Spacer(modifier = Modifier.height(24.dp))

            EditProfileTextField(label = "Username", value = username, onValueChange = { username = it })
            Spacer(modifier = Modifier.height(16.dp))
            EditProfileTextField(label = "Email Ind", value = email, onValueChange = { email = it })
            Spacer(modifier = Modifier.height(16.dp))
            EditProfileTextField(label = "Phone Number", value = phone, onValueChange = { phone = it })
            Spacer(modifier = Modifier.height(16.dp))
            EditProfileTextField(label = "Password", value = password, onValueChange = { password = it }, isPassword = true)

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { /* TODO: Implement update logic */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
            ) {
                Text("Update", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EditProfileTextField(
    label: String,
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    isPassword: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.Black)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Gray,
                unfocusedBorderColor = Color.LightGray,
                focusedTextColor = Color.Black, // Make text black
                unfocusedTextColor = Color.Black, // Make text black
                cursorColor = Color.Black,
                focusedLabelColor = Color.Black, // Make label black
                unfocusedLabelColor = Color.Black // Make label black
            )
        )
    }
}
