package com.example.vitien.domain.model

import com.google.firebase.Timestamp

data class Budgets(
    val id: String = "",
    val uid: String = "",
    val categoryId: String = "",
    val amount: Long = 0,
    val period: String = "monthly", // mặc định là tháng
    val createdAt: Timestamp? = null
)
