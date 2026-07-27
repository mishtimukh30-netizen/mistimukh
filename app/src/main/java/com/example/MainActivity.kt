package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.RestaurantApp
import com.example.ui.RestaurantViewModel
import com.example.ui.theme.GourmetHavenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GourmetHavenTheme {
                val viewModel: RestaurantViewModel = viewModel()
                RestaurantApp(viewModel = viewModel)
            }
        }
    }
}
