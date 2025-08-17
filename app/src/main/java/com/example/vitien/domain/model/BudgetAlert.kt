package com.example.vitien.domain.model

data class BudgetAlert(
    val categoryId: String,
    val spent: Long,
    val limit: Long,
    val status: AlertStatus
)

enum class AlertStatus {
    OVER_LIMIT, // vượt hạn mức
    NEAR_LIMIT, // gần đạt 80%
    OK          // an toàn
}
