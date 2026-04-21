package com.example.pcbbricks.ui.home

import androidx.compose.runtime.mutableStateListOf
import com.example.pcbbricks.R

object ProductRepository {
    private val initialProducts = listOf(
        Product("1", "cement bricks", "cementbricks.jpg"),
        Product("2", "zig zag brick", "zigzagbrick.jpg"),
        Product("3", "circle Cement Manhole Cover", "circularcementmanholecover.jpg"),
        Product("4", "cement ring size:2,3.5", "cementring.jpg"),
        Product("6", "1.5 units", "units1_5.jpg"),
        Product("7", "2 units", "units2.jpg"),
        Product("8", "survey poles", "surveypoles.jpg"),
        Product("10", "cement sheets", "cementsheets.jpg"),
        Product("11", "steel", "steelrods.jpg"),
        Product("12", "cement", "cementbag.jpg")
    )

    // Using a mutableStateListOf to ensure that UI components recompose when the list changes.
    val products = mutableStateListOf<Product>()

    // Initialize with a copy of the initial products
    init {
        products.addAll(initialProducts)
    }

    fun deleteProduct(productId: String) {
        products.removeIf { it.id == productId }
    }

    fun reset() {
        products.clear()
        products.addAll(initialProducts)
    }
}
