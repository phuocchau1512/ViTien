package com.example.vitien.utils

import com.example.vitien.R

data class NavItem(
    val iconRes: Int,
    val contentDesc: String
)

val navItems = listOf(
    NavItem(R.drawable.baseline_home_24, "Home"),
    NavItem(R.drawable.outline_list_24, "Details"),
    NavItem(R.drawable.outline_area_chart_24, "Chart"),
    NavItem(R.drawable.outline_article_person_24, "Profile")
)
