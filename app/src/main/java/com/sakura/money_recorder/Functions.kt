package com.sakura.money_recorder

import android.icu.text.SimpleDateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

fun getNowMillis(): Long {
    return System.currentTimeMillis()
}

fun convertMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy.MM.dd", Locale.getDefault())
    return formatter.format(Date(millis))
}

fun convertMillisToYearMonth(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy年MM月", Locale.getDefault())
    return formatter.format(Date(millis))
}

fun formatYen(num: Int): String {
    val numberFormat = NumberFormat.getNumberInstance(Locale.getDefault())
    return "${numberFormat.format(num)} 円"
}