package com.example.tugaswaktusholat.data

import android.content.Context
import java.util.Calendar

object SajdaDbRepository {
    private const val PREF_NAME = "sajda_central_db"

    fun isPrayerChecked(context: Context, date: String, prayerName: String): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean("log_${date}_$prayerName", false)
    }

    fun setPrayerChecked(context: Context, date: String, prayerName: String, isChecked: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean("log_${date}_$prayerName", isChecked).apply()
    }

    fun getMonthlyCompletedCount(context: Context, yearMonthPrefix: String): Pair<Int, Int> {
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val allEntries: Map<String, *> = prefs.all
        var completed = 0

        // 1. Calculate dynamic maximum days in the active month
        val cal = Calendar.getInstance()
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        // 2. Automatic target calculation (Days * 5 mandatory prayers)
        val totalPossible = maxDays * 5

        for ((_, value) in allEntries) {
            if (value == true) {
                completed++
            }
        }
        return Pair(completed, totalPossible)
    }
}
