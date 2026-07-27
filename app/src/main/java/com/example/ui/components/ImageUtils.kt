package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.R

@Composable
fun getDrawableResId(name: String, fallback: Int = R.drawable.img_food_main): Int {
    val context = LocalContext.current
    val resId = context.resources.getIdentifier(name, "drawable", context.packageName)
    return if (resId != 0) resId else fallback
}
