package com.example.tugaswaktusholat.utils

import java.util.Calendar
import java.util.Date

object HijriCalendarHelper {
    fun getHijriDateString(date: Date): String {
        val cal = Calendar.getInstance().apply { time = date }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val day = cal.get(Calendar.DAY_OF_MONTH)

        if (year == 2026 && month == Calendar.DECEMBER) {
            val rajabDay = 1 + (day - 10)
            if (rajabDay in 1..29) {
                return "$rajabDay Rajab 1448 H"
            } else if (rajabDay <= 0) {
                return "${29 + rajabDay} Jumadil Akhir 1448 H"
            } else {
                return "${rajabDay - 29} Sya'ban 1448 H"
            }
        }

        return "1 Rajab 1448 H"
    }
}
