package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.MenuItemEntity
import com.example.data.local.ReservationEntity
import com.example.data.model.CartItemWithDetail
import com.example.data.model.OrderSummary
import com.example.data.model.RestaurantLocation
import com.example.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RestaurantViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RestaurantRepository

    init {
        val database = AppDatabase.getInstance(application)
        repository = RestaurantRepository(database.restaurantDao())
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    // Navigation Tabs
    val selectedTab = MutableStateFlow(0) // 0: Menu, 1: Locations, 2: Cart, 3: Reservations

    // Menu Filters
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")
    val selectedFilter = MutableStateFlow("All") // All, Vegetarian, Spicy, Bestseller, Favorites

    // Selected items for dialogs / sheets
    val selectedMenuItem = MutableStateFlow<MenuItemEntity?>(null)
    val selectedLocationForReservation = MutableStateFlow<RestaurantLocation?>(null)
    val orderPlacedSuccess = MutableStateFlow(false)
    val reservationSuccessMessage = MutableStateFlow<String?>(null)

    // Base menu items from DB
    val rawMenuItems = repository.allMenuItems

    // Filtered Menu Items
    val filteredMenuItems: StateFlow<List<MenuItemEntity>> = combine(
        rawMenuItems,
        searchQuery,
        selectedCategory,
        selectedFilter
    ) { items, query, category, filter ->
        items.filter { item ->
            // Category check
            val matchesCategory = category == "All" || item.category.equals(category, ignoreCase = true)

            // Search query check
            val matchesSearch = query.isBlank() ||
                    item.name.contains(query, ignoreCase = true) ||
                    item.description.contains(query, ignoreCase = true)

            // Filter check
            val matchesFilter = when (filter) {
                "Vegetarian" -> item.isVegetarian
                "Spicy" -> item.isSpicy
                "Bestseller" -> item.isBestseller
                "Favorites" -> item.isFavorite
                else -> true
            }

            matchesCategory && matchesSearch && matchesFilter
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Locations
    val locations: List<RestaurantLocation> = repository.getStaticLocations()

    // Cart and Order Summary
    val cartItemsWithDetails: StateFlow<List<CartItemWithDetail>> = repository.cartWithDetails.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val orderSummary: StateFlow<OrderSummary> = repository.orderSummary.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OrderSummary(emptyList(), 0.0, 0.0, 0.0, 0.0)
    )

    // Reservations
    val reservations: StateFlow<List<ReservationEntity>> = repository.allReservations.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Actions
    fun onTabSelected(tabIndex: Int) {
        selectedTab.value = tabIndex
    }

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        selectedCategory.value = category
    }

    fun onFilterSelected(filter: String) {
        selectedFilter.value = filter
    }

    fun toggleFavorite(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(item.id, item.isFavorite)
        }
    }

    fun addToCart(menuItemId: Int, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(menuItemId, quantity)
        }
    }

    fun updateCartQuantity(menuItemId: Int, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(menuItemId, newQuantity)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun placeOrder() {
        viewModelScope.launch {
            repository.clearCart()
            orderPlacedSuccess.value = true
        }
    }

    fun dismissOrderSuccess() {
        orderPlacedSuccess.value = false
    }

    fun openReservationDialog(location: RestaurantLocation) {
        selectedLocationForReservation.value = location
    }

    fun closeReservationDialog() {
        selectedLocationForReservation.value = null
    }

    fun makeReservation(
        locationName: String,
        date: String,
        time: String,
        guestCount: Int,
        contactName: String,
        contactPhone: String
    ) {
        viewModelScope.launch {
            repository.createReservation(
                locationName = locationName,
                date = date,
                time = time,
                guestCount = guestCount,
                contactName = contactName,
                contactPhone = contactPhone
            )
            selectedLocationForReservation.value = null
            reservationSuccessMessage.value = "Table reserved successfully at $locationName for $guestCount guests on $date at $time!"
        }
    }

    fun dismissReservationSuccess() {
        reservationSuccessMessage.value = null
    }

    fun openMenuItemDetail(item: MenuItemEntity) {
        selectedMenuItem.value = item
    }

    fun closeMenuItemDetail() {
        selectedMenuItem.value = null
    }
}
