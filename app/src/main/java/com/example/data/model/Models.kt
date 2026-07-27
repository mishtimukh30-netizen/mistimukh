package com.example.data.model

import com.example.data.local.CartItemEntity
import com.example.data.local.MenuItemEntity

data class RestaurantLocation(
    val id: Int,
    val name: String,
    val tagLine: String,
    val address: String,
    val distance: String,
    val phone: String,
    val openingHours: String,
    val isOpenNow: Boolean,
    val rating: Double,
    val reviewCount: Int,
    val seatingCapacity: String,
    val Features: List<String>,
    val mapCoordinates: String
)

data class CartItemWithDetail(
    val cartItem: CartItemEntity,
    val menuItem: MenuItemEntity
)

data class OrderSummary(
    val items: List<CartItemWithDetail>,
    val subtotal: Double,
    val tax: Double,
    val deliveryOrServiceFee: Double,
    val grandTotal: Double
)
