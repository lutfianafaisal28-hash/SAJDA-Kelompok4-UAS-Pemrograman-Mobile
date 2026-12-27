package com.example.tugaswaktusholat.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.tugaswaktusholat.utils.NotificationHelper

class PrayerNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "Sholat"
        val prayerTime = intent.getStringExtra("prayer_time") ?: ""

        val prefs = context.getSharedPreferences("sajda_prefs", Context.MODE_PRIVATE)
        val isSilent = prefs.getBoolean("notif_silent", false)
        val isPreReminder = prayerName.contains("10 Min", ignoreCase = true) or prayerName.contains("Menit", ignoreCase = true)

        // 10-minute reminders or silent mode do not play adhan audio, BUT notification is still shown!
        val playAudio = !isPreReminder && !isSilent
        val isSubuh = prayerName.contains("Subuh", ignoreCase = true)

        NotificationHelper.showPrayerNotification(context, prayerName, prayerTime, isSubuh = isSubuh, playAudio = playAudio, triggerType = "ON_TIME", dateKey = "")
    }
}
