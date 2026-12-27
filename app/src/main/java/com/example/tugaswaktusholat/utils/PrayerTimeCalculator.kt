package com.example.tugaswaktusholat.utils

import java.util.Calendar
import java.util.Locale
import kotlin.math.*

object PrayerTimeCalculator {
    data class PrayerTimesResult(
        val subuh: String,
        val dzuhur: String,
        val ashar: String,
        val maghrib: String,
        val isya: String
    )

    fun calculate(lat: Double, lon: Double, calendar: Calendar = Calendar.getInstance()): PrayerTimesResult {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)

        val gamma = 2.0 * Math.PI * (dayOfYear - 1) / 365.0
        val eqTime = 229.18 * (0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) - 0.014615 * cos(2.0 * gamma) - 0.040849 * sin(2.0 * gamma))
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) - 0.006758 * cos(2.0 * gamma) + 0.000907 * sin(2.0 * gamma)
        val declRad = Math.toRadians(decl)
        val latRad = Math.toRadians(lat)

        val tzOffset = (lon / 15.0).roundToInt()

        val solarNoonUTC = 12.0 - (lon / 15.0) - (eqTime / 60.0)
        val dzuhurHourLocal = (solarNoonUTC + tzOffset + 24.0) % 24.0

        val fajrAngle = -18.0
        val cosHourAngleFajr = (sin(Math.toRadians(fajrAngle)) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad))
        val fajrHoursBeforeNoon = Math.toDegrees(acos(cosHourAngleFajr.coerceIn(-1.0, 1.0))) / 15.0
        val subuhHourLocal = (dzuhurHourLocal - fajrHoursBeforeNoon + 24.0) % 24.0

        val sunsetAngle = -0.833
        val cosHourAngleSunset = (sin(Math.toRadians(sunsetAngle)) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad))
        val sunsetHoursAfterNoon = Math.toDegrees(acos(cosHourAngleSunset.coerceIn(-1.0, 1.0))) / 15.0
        val maghribHourLocal = (dzuhurHourLocal + sunsetHoursAfterNoon + 24.0) % 24.0

        val cotanAsr = 1.0 + tan(abs(latRad - declRad))
        val altAsr = atan(1.0 / cotanAsr)
        val cosHourAngleAsr = (sin(altAsr) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad))
        val asrHoursAfterNoon = Math.toDegrees(acos(cosHourAngleAsr.coerceIn(-1.0, 1.0))) / 15.0
        val asharHourLocal = (dzuhurHourLocal + asrHoursAfterNoon + 24.0) % 24.0

        val ishaAngle = -18.0
        val cosHourAngleIsha = (sin(Math.toRadians(ishaAngle)) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad))
        val ishaHoursAfterNoon = Math.toDegrees(acos(cosHourAngleIsha.coerceIn(-1.0, 1.0))) / 15.0
        val isyaHourLocal = (dzuhurHourLocal + ishaHoursAfterNoon + 24.0) % 24.0

        return PrayerTimesResult(
            subuh = formatTime(subuhHourLocal),
            dzuhur = formatTime(dzuhurHourLocal),
            ashar = formatTime(asharHourLocal),
            maghrib = formatTime(maghribHourLocal),
            isya = formatTime(isyaHourLocal)
        )
    }

    private fun formatTime(decimalHour: Double): String {
        var h = decimalHour.toInt()
        val m = ((decimalHour - h) * 60).toInt()
        if (m >= 60) {
            h += 1
        }
        val normalizedH = (h + 24) % 24
        val normalizedM = if (m >= 60) m - 60 else if (m < 0) m + 60 else m
        return String.format(Locale.getDefault(), "%02d:%02d", normalizedH, normalizedM)
    }
}
