package com.example.pcbbricks.ui.pages

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.navigation.NavController
import com.example.pcbbricks.model.MonthlyStock
import com.example.pcbbricks.model.TrendingProduct
import com.example.pcbbricks.model.WeeklyChartData
import com.example.pcbbricks.ui.theme.YellowPrimary
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminStockScreen(
    navController: NavController,
    viewModel: AdminStockViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchStockDashboard()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stock", fontWeight = FontWeight.Bold, color = Color.Black) },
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
                    onClick = { navController.navigate("all_categories/true") },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color.Transparent
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = "Orders") },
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
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize().background(Color.Black)) {
            when (val currentState = state) {
                is AdminStockState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = YellowPrimary)
                }
                is AdminStockState.Error -> {
                    Text(
                        currentState.message,
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
                is AdminStockState.Success -> {
                    val data = currentState.data
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item { StockSummaryCards(data.monthly_stock) }
                        item { BarChartCard(data.weekly_chart) }
                        item { PieChartCard(data.trending_products) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StockSummaryCards(monthlyStock: List<MonthlyStock>) {
    val colors = listOf(
        Color(0xFF8A2BE2), // Purple
        Color(0xFF4169E1), // Royal Blue
        Color.Red,
        Color(0xFFFFA500)  // Orange
    )
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        monthlyStock.forEachIndexed { index, item ->
            StockSummaryCard(
                value = item.quantity,
                label = "This month stock(${item.product_name})",
                color = colors.getOrElse(index) { Color.Gray }
            )
        }
    }
}

@Composable
private fun StockSummaryCard(value: String, label: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A)), // Dark card
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = color,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = Color.LightGray, // Light text for dark theme
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun BarChartCard(weeklyChart: List<WeeklyChartData>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A)), // Dark card
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = Color(0xFFFFEB3B), label = "Sales") // Yellow
                Spacer(modifier = Modifier.width(16.dp))
                LegendItem(color = Color(0xFF448AFF), label = "Stock") // Blue
            }
            Spacer(modifier = Modifier.height(16.dp))
            BarChart(weeklyChart)
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 12.sp, color = Color.LightGray) // Light text
    }
}

@Composable
private fun BarChart(weeklyChart: List<WeeklyChartData>) {
    val maxQty = (weeklyChart.flatMap { listOf(it.sales_qty.toFloatOrNull() ?: 0f, it.stock_qty.toFloatOrNull() ?: 0f) }.maxOrNull() ?: 1f).coerceAtLeast(1f)
    
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            weeklyChart.forEach { data ->
                val salesHeight = (data.sales_qty.toFloatOrNull() ?: 0f) / maxQty
                val stockHeight = (data.stock_qty.toFloatOrNull() ?: 0f) / maxQty
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(modifier = Modifier.width(15.dp).fillMaxHeight(salesHeight.coerceIn(0.01f, 1f)).background(Color(0xFFFFEB3B)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(modifier = Modifier.width(15.dp).fillMaxHeight(stockHeight.coerceIn(0.01f, 1f)).background(Color(0xFF448AFF)))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
        ) {
            weeklyChart.forEach {
                Text(
                    it.week_label,
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


@Composable
private fun PieChartCard(trendingProducts: List<TrendingProduct>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A)), // Dark card
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Trending Products", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White) // Light text
            Spacer(modifier = Modifier.height(16.dp))
            PieChart(trendingProducts)
        }
    }
}

@Composable
private fun PieChart(trendingProducts: List<TrendingProduct>) {
    val colors = listOf(Color(0xFF90EE90), Color(0xFFADD8E6), Color(0xFFF08080), Color(0xFFE6E6FA))
    val slices = trendingProducts.mapIndexed { index, product ->
        Slice(product.percent.toFloat(), colors.getOrElse(index) { Color.Gray }, "${product.percent}%", product.name)
    }

    val chartSize = 220.dp
    Box(modifier = Modifier.size(chartSize), contentAlignment = Alignment.Center) {
        val density = LocalDensity.current
        val chartSizePx = with(density) { chartSize.toPx() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            var startAngle = -90f
            slices.forEach { slice ->
                drawArc(
                    color = slice.color,
                    startAngle = startAngle,
                    sweepAngle = 360f * (slice.percentage / 100f),
                    useCenter = true,
                    size = Size(size.width - 32.dp.toPx(), size.height - 32.dp.toPx()),
                    topLeft = Offset(16.dp.toPx(), 16.dp.toPx())
                )
                startAngle += 360f * (slice.percentage / 100f)
            }
        }

        slices.forEachIndexed { index, slice ->
            val angleInDegrees = -90f + (360f * (slices.take(index).sumOf { it.percentage.toDouble() } / 100f)) + (360f * (slice.percentage / 200f))
            val radius = chartSizePx / 4
            val x = (radius * cos(Math.toRadians(angleInDegrees.toDouble()))).toFloat() + chartSizePx / 2
            val y = (radius * sin(Math.toRadians(angleInDegrees.toDouble()))).toFloat() + chartSizePx / 2

            PieChartLabel(
                slice.label,
                slice.name,
                Modifier.offset {
                    IntOffset(
                        x = (x - chartSizePx / 2).toInt(),
                        y = (y - chartSizePx / 2).toInt()
                    )
                }
            )
        }
    }
}

@Composable
private fun PieChartLabel(percentage: String, name: String, modifier: Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.background(YellowPrimary, RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 2.dp)) {
            Text(text = percentage, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Text(text = name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) // Light text
    }
}

private data class Slice(val percentage: Float, val color: Color, val label: String, val name: String)
