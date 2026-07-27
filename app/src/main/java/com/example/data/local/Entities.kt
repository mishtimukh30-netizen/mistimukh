package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val category: String,
    val description: String,
    val price: Double,
    val rating: Double,
    val reviewCount: Int,
    val prepTimeMinutes: Int,
    val calories: Int,
    val isVegetarian: Boolean,
    val isSpicy: Boolean,
    val isBestseller: Boolean,
    val imageDrawableName: String,
    val isFavorite: Boolean = false
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val menuItemId: Int,
    val quantity: Int,
    val specialNotes: String = "",
    val selectedOptions: String = ""
)

@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val locationName: String,
    val date: String,
    val time: String,
    val guestCount: Int,
    val contactName: String,
    val contactPhone: String,
    val status: String = "Confirmed",
    val timestamp: Long = System.currentTimeMillis()
)
