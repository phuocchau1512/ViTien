package com.example.vitien.utils

import androidx.compose.ui.graphics.Color


data class CateItem(
    val id: String,
    val name: String,
    val type : Int
)

val cateExItems = listOf(
    CateItem("bills", "Hóa đơn",0),
    CateItem("education", "Học tập",0),
    CateItem("entertainment", "Giải trí",0),
    CateItem("family", "Gia đình",0),
    CateItem("food", "Ăn uống",0),
    CateItem("gift", "Quà",0),
    CateItem("health", "Sức khỏe",0),
    CateItem("shopping", "Mua sắm",0),
    CateItem("transport", "Di chuyển",0),
    CateItem("travel", "Du lịch",0),
    CateItem("other_expense", "Khác",0),
)

val cateInItems = listOf(
    CateItem("salary", "Lương",1),
    CateItem("bonus", "Thưởng",1),
    CateItem("business", "Kinh doanh",1),
    CateItem("freelance", "freelance",1),
    CateItem("gift_income", "Được tặng",1),
    CateItem("investment", "Đầu tư",1),
    CateItem("gift_income", "Được tặng",1),
    CateItem("other_income", "Khác",1)
)

fun getCategoryNameById(id: String): String {
    return (cateExItems + cateInItems).find { it.id == id }?.name ?: id
}

fun getCategoryColorById(id: String): Color {
    return when (id) {
        "bills" -> Color(0xFFE57373)        // đỏ nhạt
        "education" -> Color(0xFF64B5F6)    // xanh dương
        "entertainment" -> Color(0xFFFFB74D)// cam
        "family" -> Color(0xFF81C784)       // xanh lá
        "food" -> Color(0xFFFF8A65)         // cam đậm
        "gift" -> Color(0xFFBA68C8)         // tím
        "health" -> Color(0xFF4DB6AC)       // xanh ngọc
        "shopping" -> Color(0xFFF06292)     // hồng
        "transport" -> Color(0xFF7986CB)    // xanh tím
        "travel" -> Color(0xFFA1887F)       // nâu
        "other_expense" -> Color(0xFF90A4AE)// xám
        else -> Color.Gray                 // fallback
    }
}