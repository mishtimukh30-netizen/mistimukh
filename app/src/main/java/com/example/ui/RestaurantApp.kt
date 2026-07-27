package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.EventSeat
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.screens.CartScreen
import com.example.ui.screens.FoodDetailModal
import com.example.ui.screens.LocationsScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.ReservationDialog
import com.example.ui.screens.ReservationsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantApp(viewModel: RestaurantViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val filteredMenuItems by viewModel.filteredMenuItems.collectAsState()

    val cartItemsWithDetails by viewModel.cartItemsWithDetails.collectAsState()
    val orderSummary by viewModel.orderSummary.collectAsState()
    val reservations by viewModel.reservations.collectAsState()

    val selectedMenuItem by viewModel.selectedMenuItem.collectAsState()
    val selectedLocationForReservation by viewModel.selectedLocationForReservation.collectAsState()
    val orderPlacedSuccess by viewModel.orderPlacedSuccess.collectAsState()
    val reservationSuccessMessage by viewModel.reservationSuccessMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(reservationSuccessMessage) {
        reservationSuccessMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissReservationSuccess()
        }
    }

    val cartTotalCount = cartItemsWithDetails.sumOf { it.cartItem.quantity }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_restaurant_logo),
                            contentDescription = "Gourmet Haven Logo",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(1.dp, MaterialTheme.colorScheme.secondary, CircleShape),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "Gourmet Haven",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("bottom_navigation_bar"),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                // Menu Tab
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { viewModel.onTabSelected(0) },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 0) Icons.Filled.RestaurantMenu else Icons.Outlined.RestaurantMenu,
                            contentDescription = "Food Menu"
                        )
                    },
                    label = { Text("Food Menu", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_tab_menu"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )

                // Locations Tab
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { viewModel.onTabSelected(1) },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 1) Icons.Filled.LocationOn else Icons.Outlined.LocationOn,
                            contentDescription = "Locations"
                        )
                    },
                    label = { Text("Locations", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_tab_locations"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )

                // Cart Tab
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { viewModel.onTabSelected(2) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (cartTotalCount > 0) {
                                    Badge {
                                        Text("$cartTotalCount")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (selectedTab == 2) Icons.Filled.ShoppingBag else Icons.Outlined.ShoppingBag,
                                contentDescription = "Order Cart"
                            )
                        }
                    },
                    label = { Text("Order Cart", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_tab_cart"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )

                // Bookings Tab
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { viewModel.onTabSelected(3) },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 3) Icons.Filled.EventSeat else Icons.Outlined.EventSeat,
                            contentDescription = "Bookings"
                        )
                    },
                    label = { Text("Bookings", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_tab_bookings"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> MenuScreen(
                    menuItems = filteredMenuItems,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory,
                    selectedFilter = selectedFilter,
                    cartItemCount = cartTotalCount,
                    onSearchQueryChanged = viewModel::onSearchQueryChanged,
                    onCategorySelected = viewModel::onCategorySelected,
                    onFilterSelected = viewModel::onFilterSelected,
                    onItemClick = viewModel::openMenuItemDetail,
                    onAddToCart = { item -> viewModel.addToCart(item.id, 1) },
                    onToggleFavorite = viewModel::toggleFavorite
                )

                1 -> LocationsScreen(
                    locations = viewModel.locations,
                    onReserveTable = viewModel::openReservationDialog
                )

                2 -> CartScreen(
                    cartItemsWithDetails = cartItemsWithDetails,
                    orderSummary = orderSummary,
                    orderPlacedSuccess = orderPlacedSuccess,
                    onQuantityChanged = viewModel::updateCartQuantity,
                    onClearCart = viewModel::clearCart,
                    onPlaceOrder = viewModel::placeOrder,
                    onDismissSuccess = viewModel::dismissOrderSuccess
                )

                3 -> ReservationsScreen(
                    reservations = reservations,
                    onBookTableClicked = { viewModel.onTabSelected(1) }
                )
            }
        }
    }

    // Modal Food Detail Dialog
    selectedMenuItem?.let { item ->
        FoodDetailModal(
            item = item,
            onDismiss = viewModel::closeMenuItemDetail,
            onAddToCart = { qty, _ ->
                viewModel.addToCart(item.id, qty)
            }
        )
    }

    // Reservation Dialog
    selectedLocationForReservation?.let { location ->
        ReservationDialog(
            location = location,
            onDismiss = viewModel::closeReservationDialog,
            onConfirm = { date, time, guestCount, name, phone ->
                viewModel.makeReservation(location.name, date, time, guestCount, name, phone)
            }
        )
    }
}
