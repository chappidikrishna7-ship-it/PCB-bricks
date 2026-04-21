package com.example.pcbbricks.model

data class StockDashboardResponse(
    val success: Boolean,
    val data: StockDashboardData
)

data class StockDashboardData(
    val monthly_stock: List<MonthlyStock>,
    val weekly_chart: List<WeeklyChartData>,
    val trending_products: List<TrendingProduct>
)

data class MonthlyStock(
    val product_name: String,
    val quantity: String
)

data class WeeklyChartData(
    val week_label: String,
    val sales_qty: String,
    val stock_qty: String
)

data class TrendingProduct(
    val name: String,
    val percent: Int
)
