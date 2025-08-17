package com.example.vitien.domain.model

import com.google.firebase.Timestamp

data class Transaction(
    val id: String = "",
    val uid: String = "",
    val name: String = "",
    val type: Int = 0,
    val amount: Int = 0,
    val categoryId: String = "",
    val note: String = "",
    val date: Timestamp? = null,
    val createdAt: Timestamp? = null // sửa tên cho khớp
)

