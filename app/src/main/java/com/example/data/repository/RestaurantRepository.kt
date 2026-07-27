package com.example.data.repository

import com.example.data.local.CartItemEntity
import com.example.data.local.MenuItemEntity
import com.example.data.local.ReservationEntity
import com.example.data.local.RestaurantDao
import com.example.data.model.CartItemWithDetail
import com.example.data.model.OrderSummary
import com.example.data.model.RestaurantLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

class RestaurantRepository(private val dao: RestaurantDao) {

    val allMenuItems: Flow<List<MenuItemEntity>> = dao.getAllMenuItems()
    val favoriteMenuItems: Flow<List<MenuItemEntity>> = dao.getFavoriteMenuItems()
    val cartItems: Flow<List<CartItemEntity>> = dao.getCartItems()
    val allReservations: Flow<List<ReservationEntity>> = dao.getAllReservations()

    // Combine cart items with their corresponding menu items
    val cartWithDetails: Flow<List<CartItemWithDetail>> = combine(cartItems, allMenuItems) { cartList, menuList ->
        cartList.mapNotNull { cartEntity ->
            val menuItem = menuList.find { it.id == cartEntity.menuItemId }
            if (menuItem != null) {
                CartItemWithDetail(cartItem = cartEntity, menuItem = menuItem)
            } else null
        }
    }

    val orderSummary: Flow<OrderSummary> = cartWithDetails.combine(cartItems) { details, _ ->
        val subtotal = details.sumOf { it.menuItem.price * it.cartItem.quantity }
        val tax = subtotal * 0.08 // 8% tax
        val fee = if (subtotal > 0) 3.99 else 0.0
        val grandTotal = subtotal + tax + fee
        OrderSummary(
            items = details,
            subtotal = subtotal,
            tax = tax,
            deliveryOrServiceFee = fee,
            grandTotal = grandTotal
        )
    }

    suspend fun seedInitialDataIfEmpty() {
        val existing = allMenuItems.first()
        if (existing.isEmpty()) {
            val initialMenuItems = listOf(
                MenuItemEntity(
                    id = 1,
                    name = "Truffle Garlic Crust",
                    category = "Starters",
                    description = "Crispy golden baked breadsticks glazed with black truffle garlic butter, fresh parsley, served with roasted marinara dip.",
                    price = 12.99,
                    rating = 4.9,
                    reviewCount = 312,
                    prepTimeMinutes = 12,
                    calories = 420,
                    isVegetarian = true,
                    isSpicy = false,
                    isBestseller = true,
                    imageDrawableName = "img_food_appetizer",
                    isFavorite = false
                ),
                MenuItemEntity(
                    id = 2,
                    name = "Prime Ribeye Steak",
                    category = "Main Course",
                    description = "12oz USDA Prime hand-cut ribeye steak, pan-seared with rosemary garlic butter, served with roasted asparagus and baby potatoes.",
                    price = 34.50,
                    rating = 4.9,
                    reviewCount = 540,
                    prepTimeMinutes = 22,
                    calories = 820,
                    isVegetarian = false,
                    isSpicy = false,
                    isBestseller = true,
                    imageDrawableName = "img_food_main",
                    isFavorite = true
                ),
                MenuItemEntity(
                    id = 3,
                    name = "Decadent Lava Cake",
                    category = "Desserts",
                    description = "Rich Belgian chocolate cake with a molten dark chocolate center, accompanied by vanilla bean ice cream & fresh raspberries.",
                    price = 11.00,
                    rating = 4.8,
                    reviewCount = 280,
                    prepTimeMinutes = 15,
                    calories = 510,
                    isVegetarian = true,
                    isSpicy = false,
                    isBestseller = true,
                    imageDrawableName = "img_food_dessert",
                    isFavorite = true
                ),
                MenuItemEntity(
                    id = 4,
                    name = "Burrata & Heirloom Salad",
                    category = "Starters",
                    description = "Fresh Italian Burrata cheese paired with ripe heirloom tomatoes, basil pesto glaze, aged balsamic reduction, and toasted pine nuts.",
                    price = 14.50,
                    rating = 4.7,
                    reviewCount = 195,
                    prepTimeMinutes = 10,
                    calories = 380,
                    isVegetarian = true,
                    isSpicy = false,
                    isBestseller = false,
                    imageDrawableName = "img_food_appetizer",
                    isFavorite = false
                ),
                MenuItemEntity(
                    id = 5,
                    name = "Wild Mushroom Risotto",
                    category = "Main Course",
                    description = "Creamy Arborio rice slow-cooked with wild porcini mushrooms, black truffle oil, white wine, and freshly shaved Parmesan.",
                    price = 22.00,
                    rating = 4.8,
                    reviewCount = 210,
                    prepTimeMinutes = 20,
                    calories = 610,
                    isVegetarian = true,
                    isSpicy = false,
                    isBestseller = false,
                    imageDrawableName = "img_food_main",
                    isFavorite = false
                ),
                MenuItemEntity(
                    id = 6,
                    name = "Wood-Fired Margherita",
                    category = "Pizza & Pasta",
                    description = "Traditional Neapolitan sourdough crust, San Marzano tomato sauce, fresh mozzarella di bufala, fragrant basil leaves, & extra virgin olive oil.",
                    price = 18.50,
                    rating = 4.9,
                    reviewCount = 420,
                    prepTimeMinutes = 14,
                    calories = 680,
                    isVegetarian = true,
                    isSpicy = false,
                    isBestseller = true,
                    imageDrawableName = "img_food_appetizer",
                    isFavorite = false
                ),
                MenuItemEntity(
                    id = 7,
                    name = "Lobster Fettuccine Alfredo",
                    category = "Pizza & Pasta",
                    description = "Handmade egg fettuccine tossed with butter-poached Maine lobster tail in a rich garlic Parmesan cream sauce.",
                    price = 28.00,
                    rating = 4.9,
                    reviewCount = 310,
                    prepTimeMinutes = 18,
                    calories = 790,
                    isVegetarian = false,
                    isSpicy = false,
                    isBestseller = true,
                    imageDrawableName = "img_food_main",
                    isFavorite = false
                ),
                MenuItemEntity(
                    id = 8,
                    name = "Gourmet Wagyu Burger",
                    category = "Chef Specials",
                    description = "American Wagyu beef patty, caramelized onions, smoked gouda, truffle mayo, brioche bun, served with seasoned steak fries.",
                    price = 24.00,
                    rating = 4.9,
                    reviewCount = 480,
                    prepTimeMinutes = 16,
                    calories = 890,
                    isVegetarian = false,
                    isSpicy = true,
                    isBestseller = true,
                    imageDrawableName = "img_food_main",
                    isFavorite = false
                ),
                MenuItemEntity(
                    id = 9,
                    name = "Artisanal Tiramisu",
                    category = "Desserts",
                    description = "Layered espresso-soaked ladyfingers, velvety mascarpone cream, dark chocolate shavings, & dusting of Valrhona cocoa.",
                    price = 9.50,
                    rating = 4.7,
                    reviewCount = 180,
                    prepTimeMinutes = 8,
                    calories = 420,
                    isVegetarian = true,
                    isSpicy = false,
                    isBestseller = false,
                    imageDrawableName = "img_food_dessert",
                    isFavorite = false
                ),
                MenuItemEntity(
                    id = 10,
                    name = "Fresh Berry Mojito",
                    category = "Beverages",
                    description = "Refreshing sparkling mocktail infused with crushed raspberries, mint, freshly squeezed lime juice, & organic agave nectar.",
                    price = 7.50,
                    rating = 4.8,
                    reviewCount = 150,
                    prepTimeMinutes = 5,
                    calories = 140,
                    isVegetarian = true,
                    isSpicy = false,
                    isBestseller = false,
                    imageDrawableName = "img_restaurant_hero",
                    isFavorite = false
                )
            )
            dao.insertMenuItems(initialMenuItems)
        }
    }

    fun getStaticLocations(): List<RestaurantLocation> {
        return listOf(
            RestaurantLocation(
                id = 1,
                name = "Gourmet Haven - Downtown Flagship",
                tagLine = "Our Premiere Fine Dining Experience",
                address = "452 Culinary Boulevard, Downtown District",
                distance = "0.8 km away",
                phone = "+1 (555) 234-8890",
                openingHours = "11:00 AM - 11:00 PM Daily",
                isOpenNow = true,
                rating = 4.9,
                reviewCount = 1240,
                seatingCapacity = "120 Seats",
                Features = listOf("Rooftop Terrace", "Valet Parking", "Private Dining", "Live Jazz"),
                mapCoordinates = "37.7749,-122.4194"
            ),
            RestaurantLocation(
                id = 2,
                name = "Gourmet Haven - Riverside Bistro",
                tagLine = "Scenic Waterfront Dining & Lounge",
                address = "108 Riverfront Promenade, Bayfront Area",
                distance = "2.4 km away",
                phone = "+1 (555) 456-9120",
                openingHours = "10:30 AM - 10:00 PM Daily",
                isOpenNow = true,
                rating = 4.8,
                reviewCount = 850,
                seatingCapacity = "95 Seats",
                Features = listOf("Waterfront View", "Outdoor Heating", "Craft Lounge", "Pet Friendly Patio"),
                mapCoordinates = "37.7833,-122.4167"
            ),
            RestaurantLocation(
                id = 3,
                name = "Gourmet Haven - Uptown Plaza",
                tagLine = "Contemporary Italian & Grill",
                address = "789 Parkview Heights, Suite 12",
                distance = "4.1 km away",
                phone = "+1 (555) 789-3344",
                openingHours = "11:30 AM - 10:30 PM Daily",
                isOpenNow = false,
                rating = 4.7,
                reviewCount = 620,
                seatingCapacity = "80 Seats",
                Features = listOf("Wine Cellar", "Chef's Table", "Garden Courtyard", "Cocktail Bar"),
                mapCoordinates = "37.7900,-122.4000"
            )
        )
    }

    suspend fun toggleFavorite(menuItemId: Int, currentFavorite: Boolean) {
        dao.updateFavoriteStatus(menuItemId, !currentFavorite)
    }

    suspend fun addToCart(menuItemId: Int, quantity: Int = 1) {
        val currentCart = cartItems.first()
        val existing = currentCart.find { it.menuItemId == menuItemId }
        if (existing != null) {
            dao.updateCartItem(existing.copy(quantity = existing.quantity + quantity))
        } else {
            dao.insertCartItem(CartItemEntity(menuItemId = menuItemId, quantity = quantity))
        }
    }

    suspend fun updateCartQuantity(menuItemId: Int, newQuantity: Int) {
        val currentCart = cartItems.first()
        val existing = currentCart.find { it.menuItemId == menuItemId }
        if (existing != null) {
            if (newQuantity <= 0) {
                dao.deleteCartItemByMenuItemId(menuItemId)
            } else {
                dao.updateCartItem(existing.copy(quantity = newQuantity))
            }
        }
    }

    suspend fun clearCart() {
        dao.clearCart()
    }

    suspend fun createReservation(
        locationName: String,
        date: String,
        time: String,
        guestCount: Int,
        contactName: String,
        contactPhone: String
    ) {
        dao.insertReservation(
            ReservationEntity(
                locationName = locationName,
                date = date,
                time = time,
                guestCount = guestCount,
                contactName = contactName,
                contactPhone = contactPhone
            )
        )
    }
}
