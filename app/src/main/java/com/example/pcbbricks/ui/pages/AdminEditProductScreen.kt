package com.example.pcbbricks.ui.pages

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.example.pcbbricks.network.RetrofitClient
import com.example.pcbbricks.ui.theme.YellowPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEditProductScreen(
    navController: NavController,
    productId: String?,
    viewModel: EditProductViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val product by viewModel.product.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedImageUri by viewModel.selectedImageUri.collectAsState()

    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var discount by remember { mutableStateOf("0") }
    var stock by remember { mutableStateOf("0") }
    var categoryId by remember { mutableStateOf("1") }
    var districts by remember { mutableStateOf("") }
    var loadingCharge by remember { mutableStateOf("1.50") }
    var transportUnder80 by remember { mutableStateOf("70.0") }
    var transportAbove80 by remember { mutableStateOf("120.0") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.onImageSelected(uri)
    }

    LaunchedEffect(productId) {
        if (productId != null) {
            viewModel.fetchProductDetails(productId)
            viewModel.fetchCategories()
        }
    }

    LaunchedEffect(product) {
        product?.let {
            name = it.name
            price = it.price.toString()
            description = it.description ?: ""
            discount = it.discount.toString()
            stock = it.stock.toString()
            categoryId = it.category_id.toString()
            districts = it.districts ?: ""
            loadingCharge = it.loading_charge?.toString() ?: "1.50"
            transportUnder80 = it.transport_under_80?.toString() ?: "70.0"
            transportAbove80 = it.transport_above_80?.toString() ?: "120.0"
        }
    }

    LaunchedEffect(state) {
        when (state) {
            is EditProductState.Success -> {
                Toast.makeText(context, (state as EditProductState.Success).message, Toast.LENGTH_SHORT).show()
                navController.popBackStack()
                viewModel.resetState()
            }
            is EditProductState.Error -> {
                Toast.makeText(context, (state as EditProductState.Error).message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Product", fontWeight = FontWeight.Bold, color = Color.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YellowPrimary)
            )
        },
        containerColor = Color.Black
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Image Picker
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1A1A1A))
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedImageUri != null) {
                            Image(
                                painter = rememberAsyncImagePainter(selectedImageUri),
                                contentDescription = "Selected Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else if (!product?.image.isNullOrEmpty()) {
                            val imgUrl = "${RetrofitClient.BASE_URL}images/${product?.image}"
                            AsyncImage(
                                model = imgUrl,
                                contentDescription = "Current Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(50.dp))
                                Text("Tap to change image", color = Color.Gray)
                            }
                        }
                    }
                }

                item {
                    EditField(label = "Product Name", value = name, onValueChange = { name = it })
                }
                item {
                    EditField(label = "Price (₹)", value = price, onValueChange = { price = it }, keyboardType = KeyboardType.Number)
                }
                item {
                    EditField(label = "Description", value = description, onValueChange = { description = it }, singleLine = false)
                }
                item {
                    EditField(label = "Delivery Districts (e.g. Chennai, Madurai)", value = districts, onValueChange = { districts = it }, singleLine = false)
                }
                item {
                    EditField(label = "Loading Charge (₹ per item)", value = loadingCharge, onValueChange = { loadingCharge = it }, keyboardType = KeyboardType.Number)
                }
                item {
                    EditField(label = "Transport Charge (≤ 80KM)", value = transportUnder80, onValueChange = { transportUnder80 = it }, keyboardType = KeyboardType.Number)
                }
                item {
                    EditField(label = "Transport Charge (> 80KM)", value = transportAbove80, onValueChange = { transportAbove80 = it }, keyboardType = KeyboardType.Number)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            EditField(label = "Discount %", value = discount, onValueChange = { discount = it }, keyboardType = KeyboardType.Number)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            EditField(label = "Stock", value = stock, onValueChange = { stock = it }, keyboardType = KeyboardType.Number)
                        }
                    }
                }

                item {
                    var expanded by remember { mutableStateOf(false) }
                    val selectedCategory = categories.find { it.id == categoryId }

                    Text("Category", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = YellowPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedCategory?.name ?: "Select Category",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = YellowPrimary,
                                unfocusedBorderColor = Color.Gray,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(Color(0xFF1A1A1A))
                        ) {
                            categories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name, color = Color.White) },
                                    onClick = {
                                        categoryId = category.id
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { 
                    if (productId != null) {
                        viewModel.updateProduct(context, productId, name, price, description, discount, stock, categoryId, districts, loadingCharge, transportUnder80, transportAbove80)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary),
                enabled = state !is EditProductState.Loading
            ) {
                if (state is EditProductState.Loading) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                } else {
                    Text("Save Changes", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun EditField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = YellowPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = YellowPrimary,
                unfocusedBorderColor = Color.Gray,
                cursorColor = YellowPrimary,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )
        )
    }
}
