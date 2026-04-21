package com.example.pcbbricks.ui.pages

import androidx.compose.runtime.mutableStateListOf

object CartState {
    val cartItems = mutableStateListOf<CartItem>()

    fun addItem(item: CartItem) {
        val existingItem = cartItems.find { it.name == item.name }
        if (existingItem != null) {
            increaseQuantity(existingItem)
        } else {
            cartItems.add(item)
        }
    }

    fun removeItem(item: CartItem) {
        cartItems.remove(item)
    }

    fun increaseQuantity(item: CartItem) {
        val index = cartItems.indexOf(item)
        if (index != -1) {
            val currentQuantity = item.quantity.toIntOrNull() ?: 0
            val updatedItem = item.copy(quantity = (currentQuantity + 1).toString())
            cartItems[index] = updatedItem
        }
    }

    fun decreaseQuantity(item: CartItem) {
        val index = cartItems.indexOf(item)
        if (index != -1) {
            val currentQuantity = item.quantity.toIntOrNull() ?: 1
            if (currentQuantity > 1) {
                val updatedItem = item.copy(quantity = (currentQuantity - 1).toString())
                cartItems[index] = updatedItem
            } else {
                removeItem(item)
            }
        }
    }
}
