package com.example.vitien.utils

import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

fun formatVnd(amount: Long): String {
    val locale = Locale.forLanguageTag("vi-VN")
    val formatter = NumberFormat.getInstance(locale)
    return formatter.format(amount) + " VND"
}

fun createTimestamp(year: Int, month: Int, day: Int): Timestamp {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1) // Calendar.MONTH bắt đầu từ 0
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return Timestamp(cal.time)
}

fun formatAmount(input: String): String {
    return input.replace(",", "") // bỏ dấu cũ
        .takeIf { it.isNotEmpty() }
        ?.toLongOrNull()
        ?.let { "%,d".format(it) } // thêm dấu phẩy
        ?: ""
}

fun formatLargeVnd(amount: Long): String {
    return if (amount >= 100_000_000) {
        "${amount / 1_000_000} tr"
    } else {
        formatVnd(amount) // dùng formatVnd hiện tại của bạn
    }
}
