package com.example.tugaswaktusholat.utils

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.tugaswaktusholat.MainActivity
import com.example.tugaswaktusholat.R
import com.example.tugaswaktusholat.service.PrayerNotificationReceiver
import java.util.Calendar
import java.util.Locale

object NotificationHelper {
    const val CHANNEL_ID = "sajda_prayer_channel"
    const val CHANNEL_NAME = "Pengingat Waktu Sholat SAJDA"

    const val CHANNEL_ID_SILENT = "sajda_prayer_silent_channel"
    const val CHANNEL_NAME_SILENT = "Pengingat Waktu Sholat (Mode Senyap)"

    private var mediaPlayer: MediaPlayer? = null
    private val triggeredSet = mutableSetOf<String>()

    fun resetTriggers() {
        triggeredSet.clear()
    }

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // 1. Normal Channel with sound
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()

            val normalChannel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Channel utama untuk alarm dan pengingat adzan waktu sholat SAJDA"
                enableLights(true)
                enableVibration(true)
                setSound(soundUri, audioAttributes)
            }
            notificationManager.createNotificationChannel(normalChannel)

            // 2. Silent Channel without sound (for Silent Mode)
            val silentChannel = NotificationChannel(CHANNEL_ID_SILENT, CHANNEL_NAME_SILENT, NotificationManager.IMPORTANCE_LOW).apply {
                description = "Channel senyap untuk pengingat sholat SAJDA tanpa suara"
                enableLights(false)
                enableVibration(true)
                setSound(null, null)
            }
            notificationManager.createNotificationChannel(silentChannel)
        }
    }

    fun showPrayerNotification(
        context: Context,
        prayerName: String,
        time: String,
        isSubuh: Boolean = false,
        playAudio: Boolean = true,
        triggerType: String = "ON_TIME",
        dateKey: String = ""
    ) {
        // Anti-trigger duplicate check per day/session
        val fullTriggerKey = "${dateKey}_${prayerName}_$triggerType"
        if (dateKey.isNotEmpty() && triggeredSet.contains(fullTriggerKey)) {
            return
        }
        if (dateKey.isNotEmpty()) {
            triggeredSet.add(fullTriggerKey)
        }

        createNotificationChannels(context)

        val prefs = context.getSharedPreferences("sajda_prefs", Context.MODE_PRIVATE)
        val suaraAzan = prefs.getBoolean("notif_azan", true)
        val modeSenyap = prefs.getBoolean("notif_silent", false)

        // Check POST_NOTIFICATIONS permission on Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(context, "Izin notifikasi (POST_NOTIFICATIONS) belum diberikan!", Toast.LENGTH_LONG).show()
                return
            }
        }

        val activeChannelId = if (modeSenyap) CHANNEL_ID_SILENT else CHANNEL_ID

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, activeChannelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(if (modeSenyap) "Waktu Sholat $prayerName [Mode Senyap] 🔕" else "Waktu Sholat $prayerName Telah Tiba 🕌")
            .setContentText("Saatnya menunaikan ibadah sholat $prayerName ($time). Mari raih keberkahan.")
            .setPriority(if (modeSenyap) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Ensure .notify() is ALWAYS called without early return when silentMode is true
        notificationManager.notify(prayerName.hashCode(), builder.build())

        if (modeSenyap) {
            Toast.makeText(context, "Notifikasi $prayerName dikirim dalam Mode Senyap (tanpa suara adzan).", Toast.LENGTH_SHORT).show()
        }

        // Audio rules: Only play adhan if playAudio is true AND suaraAzan is true AND modeSenyap is false
        if (playAudio && suaraAzan && !modeSenyap) {
            stopAudio()
            try {
                val rawResId = if (isSubuh || prayerName.contains("Subuh", ignoreCase = true)) {
                    R.raw.adzan_subuh
                } else {
                    R.raw.adzan_umum
                }
                mediaPlayer = MediaPlayer.create(context, rawResId).apply {
                    start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun stopAudio() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
            mediaPlayer = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun schedulePrayerAlarm(context: Context, prayerName: String, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
            putExtra("prayer_name", prayerName)
            putExtra("prayer_time", String.format(Locale.getDefault(), "%02d:%02d", hour, minute))
        }

        val requestCode = prayerName.hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1)
            }
        }

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } catch (e: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    }
}
