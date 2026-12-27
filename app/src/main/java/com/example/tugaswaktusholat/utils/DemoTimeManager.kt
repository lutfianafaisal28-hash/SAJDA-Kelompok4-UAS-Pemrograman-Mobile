package com.example.tugaswaktusholat.utils

import java.util.Calendar
import java.util.Locale

object DemoTimeManager {
    var isDemoActive: Boolean = false
    private var currentDemoCalendar: Calendar = Calendar.getInstance()

    fun setDemoTime(hour: Int, minute: Int) {
        isDemoActive = true
        currentDemoCalendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }
        NotificationHelper.resetTriggers()
    }

    fun clearDemoTime() {
        isDemoActive = false
        NotificationHelper.resetTriggers()
    }

    fun advanceOneSecond() {
        if (isDemoActive) {
            currentDemoCalendar.add(Calendar.SECOND, 1)
        }
    }

    fun getDemoCalendar(): Calendar {
        return currentDemoCalendar.clone() as Calendar
    }

    fun getDemoTime(): Pair<Int, Int> {
        return Pair(currentDemoCalendar.get(Calendar.HOUR_OF_DAY), currentDemoCalendar.get(Calendar.MINUTE))
    }

    fun getDemoDateKey(): String {
        val y = currentDemoCalendar.get(Calendar.YEAR)
        val m = currentDemoCalendar.get(Calendar.MONTH) + 1
        val d = currentDemoCalendar.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m, d)
    }
}
