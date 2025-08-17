package com.example.vitien.domain.model

import androidx.compose.ui.graphics.Color

data class CategoryStat(
    val name: String,
    val value: Float,
    val color: Color? = null
)