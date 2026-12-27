package com.example.tugaswaktusholat.utils

import java.util.TimeZone
import kotlin.math.roundToInt

object TimeZoneHelper {
    fun getTimeZoneForLocation(locationName: String, longitude: Double): TimeZone {
        return when {
            locationName.contains("Tokyo", ignoreCase = true) || locationName.contains("Japan", ignoreCase = true) -> TimeZone.getTimeZone("Asia/Tokyo")
            locationName.contains("Beijing", ignoreCase = true) || locationName.contains("China", ignoreCase = true) || locationName.contains("Shanghai", ignoreCase = true) -> TimeZone.getTimeZone("Asia/Shanghai")
            locationName.contains("Kuala Lumpur", ignoreCase = true) || locationName.contains("Malaysia", ignoreCase = true) -> TimeZone.getTimeZone("Asia/Kuala_Lumpur")
            locationName.contains("Singapore", ignoreCase = true) -> TimeZone.getTimeZone("Asia/Singapore")
            locationName.contains("London", ignoreCase = true) || locationName.contains("UK", ignoreCase = true) -> TimeZone.getTimeZone("Europe/London")
            locationName.contains("Mecca", ignoreCase = true) || locationName.contains("Makkah", ignoreCase = true) || locationName.contains("Saudi", ignoreCase = true) -> TimeZone.getTimeZone("Asia/Riyadh")
            locationName.contains("New York", ignoreCase = true) || locationName.contains("USA", ignoreCase = true) -> TimeZone.getTimeZone("America/New_York")
            locationName.contains("Makassar", ignoreCase = true) || locationName.contains("Bali", ignoreCase = true) -> TimeZone.getTimeZone("Asia/Makassar")
            locationName.contains("Jayapura", ignoreCase = true) -> TimeZone.getTimeZone("Asia/Jayapura")
            else -> {
                val offsetHours = (longitude / 15.0).roundToInt()
                val id = if (offsetHours >= 0) "+$offsetHours" else "$offsetHours"
                TimeZone.getTimeZone("GMT$id")
            }
        }
    }
}
