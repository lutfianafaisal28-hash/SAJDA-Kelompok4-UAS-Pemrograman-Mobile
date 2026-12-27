package com.example.tugaswaktusholat.data

data class PrayerTime(
    val name: String,
    val time: String,
    val isNext: Boolean = false,
    val isPassed: Boolean = false,
    val notificationEnabled: Boolean = true
)

object PrayerRepository {
    val defaultPrayers = listOf(
        PrayerTime("Subuh", "04:12", isPassed = true),
        PrayerTime("Terbit", "05:28", isPassed = true),
        PrayerTime("Dzuhur", "11:45", isNext = true),
        PrayerTime("Ashar", "15:05"),
        PrayerTime("Maghrib", "17:52"),
        PrayerTime("Isya", "19:02")
    )
}
