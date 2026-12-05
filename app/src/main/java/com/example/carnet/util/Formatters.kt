package com.example.carnet.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 12500 -> "12 500" (espace insécable comme séparateur de milliers). */
fun formatNumber(value: Long): String {
    val symbols = DecimalFormatSymbols(Locale.FRANCE).apply { groupingSeparator = '\u00A0' }
    return DecimalFormat("#,##0", symbols).format(value)
}

/** 12500 -> "12 500 Ar" */
fun formatAr(value: Long): String = "${formatNumber(value)}\u00A0Ar"

/** "Aujourd'hui · 12:10", "Hier · 18:30", "22 nov. · 16:00" */
fun formatDate(timestamp: Long): String {
    val dateTime = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault())
    val today = LocalDate.now()
    val day = when (dateTime.toLocalDate()) {
        today -> "Aujourd'hui"
        today.minusDays(1) -> "Hier"
        else -> dateTime.format(DateTimeFormatter.ofPattern("d MMM", Locale.FRENCH))
    }
    return "$day · ${dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))}"
}
