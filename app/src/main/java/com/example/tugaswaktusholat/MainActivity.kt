package com.example.tugaswaktusholat

import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.tugaswaktusholat.data.SajdaDbRepository
import com.example.tugaswaktusholat.utils.DemoTimeManager
import com.example.tugaswaktusholat.utils.HijriCalendarHelper
import com.example.tugaswaktusholat.utils.NotificationHelper
import com.example.tugaswaktusholat.utils.PrayerTimeCalculator
import com.example.tugaswaktusholat.utils.TimeZoneHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var tvLiveClock: TextView
    private lateinit var tvLiveDate: TextView
    private lateinit var tvNextPrayerName: TextView
    private lateinit var tvNextPrayerTime: TextView
    private lateinit var tvCountdown: TextView
    private lateinit var tvDemoBadge: TextView
    private lateinit var layoutPrayerListContainer: LinearLayout

    private val clockHandler = Handler(Looper.getMainLooper())

    // Custom Time Simulation
    private var customHour: Int? = null
    private var customMinute: Int? = null
    private var customSecond = 0

    private val clockRunnable = object : Runnable {
        override fun run() {
            updateRealtimeClockAndPrayerLogic()
            clockHandler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvLiveClock = findViewById(R.id.tvLiveClock)
        tvLiveDate = findViewById(R.id.tvLiveDate)
        tvNextPrayerName = findViewById(R.id.tvNextPrayerName)
        tvNextPrayerTime = findViewById(R.id.tvNextPrayerTime)
        tvCountdown = findViewById(R.id.tvCountdown)
        tvDemoBadge = findViewById(R.id.tvDemoBadge)
        layoutPrayerListContainer = findViewById(R.id.layoutPrayerListContainer)

        // Load saved location
        val prefs = getSharedPreferences("sajda_prefs", MODE_PRIVATE)
        val savedLocation = prefs.getString("selected_location", "Bandung, Jawa Barat, Indonesia")
        findViewById<TextView>(R.id.tvLocationHeader).text = savedLocation

        // Load session-based global demo time if active
        if (DemoTimeManager.isDemoActive) {
            val (dh, dm) = DemoTimeManager.getDemoTime()
            customHour = dh
            customMinute = dm
            customSecond = 0
            tvDemoBadge.text = String.format(Locale.getDefault(), "Demo: %02d:%02d ⏱️", dh, dm)
        }

        // Allow clicking location to change it
        findViewById<TextView>(R.id.tvLocationHeader).setOnClickListener {
            startActivity(Intent(this, LocationChoiceActivity::class.java))
        }

        // Click on Demo Badge or Live Clock
        val openTimePicker = {
            if (DemoTimeManager.isDemoActive) {
                AlertDialog.Builder(this)
                    .setTitle("Pengaturan Waktu Demo")
                    .setMessage("Mode demo saat ini sedang aktif.")
                    .setPositiveButton("Ubah Jam Demo") { _, _ ->
                        showTimePickerDialog()
                    }
                    .setNeutralButton("Kembali ke Waktu Otomatis") { _, _ ->
                        DemoTimeManager.clearDemoTime()
                        customHour = null
                        customMinute = null
                        customSecond = 0
                        tvDemoBadge.text = "Atur Waktu Demo ⏱️"
                        Toast.makeText(this, "Kembali ke Waktu Sistem Real-time", Toast.LENGTH_SHORT).show()
                        updateRealtimeClockAndPrayerLogic()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            } else {
                showTimePickerDialog()
            }
        }

        tvDemoBadge.setOnClickListener { openTimePicker() }
        tvLiveClock.setOnClickListener { openTimePicker() }

        // Long click Demo Badge to reset back to Real-time System Clock
        tvDemoBadge.setOnLongClickListener {
            customHour = null
            customMinute = null
            customSecond = 0
            DemoTimeManager.clearDemoTime()
            tvDemoBadge.text = "Atur Waktu Demo ⏱️"
            Toast.makeText(this, "Kembali ke Waktu Sistem Real-time", Toast.LENGTH_SHORT).show()
            updateRealtimeClockAndPrayerLogic()
            true
        }

        // Quick tools (Tasbih & Notif only)
        findViewById<LinearLayout>(R.id.toolTasbih).setOnClickListener {
            startActivity(Intent(this, TasbihActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.toolNotif).setOnClickListener {
            startActivity(Intent(this, NotificationSettingsActivity::class.java))
        }
        findViewById<TextView>(R.id.tvMoreJadwal).setOnClickListener {
            startActivity(Intent(this, JadwalActivity::class.java))
        }

        // Bottom Navigation
        findViewById<LinearLayout>(R.id.navHome).setOnClickListener { /* Already here */ }
        findViewById<LinearLayout>(R.id.navJadwal).setOnClickListener {
            startActivity(Intent(this, JadwalActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navQibla).setOnClickListener {
            startActivity(Intent(this, QiblaActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navTracker).setOnClickListener {
            startActivity(Intent(this, TrackerActivity::class.java))
            finish()
        }
    }

    private fun showTimePickerDialog() {
        val prefs = getSharedPreferences("sajda_prefs", MODE_PRIVATE)
        val savedLocation = prefs.getString("selected_location", "Bandung, Jawa Barat, Indonesia") ?: "Bandung"
        val lon = prefs.getFloat("longitude", 107.6191f).toDouble()
        val tz = TimeZoneHelper.getTimeZoneForLocation(savedLocation, lon)
        val cal = Calendar.getInstance(tz)

        val initialHour = customHour ?: cal.get(Calendar.HOUR_OF_DAY)
        val initialMin = customMinute ?: cal.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                customHour = selectedHour
                customMinute = selectedMinute
                customSecond = 0
                DemoTimeManager.setDemoTime(selectedHour, selectedMinute)
                tvDemoBadge.text = String.format(Locale.getDefault(), "Demo: %02d:%02d ⏱️", selectedHour, selectedMinute)
                Toast.makeText(this, "Jam demo diatur ke ${String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute)} (Global).", Toast.LENGTH_LONG).show()
                updateRealtimeClockAndPrayerLogic()
            },
            initialHour,
            initialMin,
            true
        )
        timePickerDialog.setTitle("Atur Jam Simulasi Demo")
        timePickerDialog.show()
    }

    private fun updateRealtimeClockAndPrayerLogic() {
        val currentHour: Int
        val currentMin: Int
        val currentSec: Int
        val activeDateKey: String

        val prefs = getSharedPreferences("sajda_prefs", MODE_PRIVATE)
        val savedLocation = prefs.getString("selected_location", "Bandung, Jawa Barat, Indonesia") ?: "Bandung"
        val lat = prefs.getFloat("latitude", -6.9175f).toDouble()
        val lon = prefs.getFloat("longitude", 107.6191f).toDouble()
        val tz = TimeZoneHelper.getTimeZoneForLocation(savedLocation, lon)

        if (DemoTimeManager.isDemoActive) {
            DemoTimeManager.advanceOneSecond()
            val cal = DemoTimeManager.getDemoCalendar()
            currentHour = cal.get(Calendar.HOUR_OF_DAY)
            currentMin = cal.get(Calendar.MINUTE)
            currentSec = cal.get(Calendar.SECOND)
            activeDateKey = DemoTimeManager.getDemoDateKey()
            tvDemoBadge.text = String.format(Locale.getDefault(), "Demo: %02d:%02d:%02d ⏱️", currentHour, currentMin, currentSec)
        } else {
            val cal = Calendar.getInstance(tz)
            currentHour = cal.get(Calendar.HOUR_OF_DAY)
            currentMin = cal.get(Calendar.MINUTE)
            currentSec = cal.get(Calendar.SECOND)
            val df = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            df.timeZone = tz
            activeDateKey = df.format(cal.time)
        }

        tvLiveClock.text = String.format(Locale.getDefault(), "%02d:%02d:%02d", currentHour, currentMin, currentSec)

        // Live Date & Hijri
        val dateFormat = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID"))
        dateFormat.timeZone = tz
        val dateObj = if (DemoTimeManager.isDemoActive) DemoTimeManager.getDemoCalendar().time else Calendar.getInstance(tz).time
        val hijriStr = HijriCalendarHelper.getHijriDateString(dateObj)
        tvLiveDate.text = "${dateFormat.format(dateObj)}\n$hijriStr"

        // Calculate dynamic prayer times based on saved coordinates
        val prayerTimesCalc = PrayerTimeCalculator.calculate(lat, lon)
        val prayerTimes = listOf(
            Pair("Subuh", prayerTimesCalc.subuh),
            Pair("Dzuhur", prayerTimesCalc.dzuhur),
            Pair("Ashar", prayerTimesCalc.ashar),
            Pair("Maghrib", prayerTimesCalc.maghrib),
            Pair("Isya", prayerTimesCalc.isya)
        )

        // Calculate current total seconds of the day
        val currentTotalSec = (currentHour * 3600) + (currentMin * 60) + currentSec

        var nextPrayer: Pair<String, String>? = null
        var nextPrayerTotalSec = 0

        for ((name, timeStr) in prayerTimes) {
            val parts = timeStr.split(":")
            val pHour = parts[0].toInt()
            val pMin = parts[1].toInt()
            val pTotalSec = (pHour * 3600) + (pMin * 60)

            // Anti-trigger duplicate check for 10-min pre-reminder and on-time adhan
            val pre10Sec = pTotalSec - 600
            val isSubuh = name.contains("Subuh", ignoreCase = true)

            if (currentTotalSec == pre10Sec) {
                NotificationHelper.showPrayerNotification(
                    context = this,
                    prayerName = "$name (10 Menit Lagi)",
                    time = timeStr,
                    isSubuh = isSubuh,
                    playAudio = false, // 10-min pre-reminder never plays adhan audio
                    triggerType = "PRE_10MIN",
                    dateKey = activeDateKey
                )
            } else if (currentTotalSec == pTotalSec) {
                NotificationHelper.showPrayerNotification(
                    context = this,
                    prayerName = name,
                    time = timeStr,
                    isSubuh = isSubuh,
                    playAudio = true, // On-time prayer notification obeys adhan rules
                    triggerType = "ON_TIME",
                    dateKey = activeDateKey
                )
            }

            if (pTotalSec > currentTotalSec) {
                nextPrayer = Pair(name, timeStr)
                nextPrayerTotalSec = pTotalSec
                break
            }
        }

        if (nextPrayer == null) {
            // All prayers today passed -> Next is Subuh tomorrow
            nextPrayer = Pair("Subuh", prayerTimesCalc.subuh)
            val parts = prayerTimesCalc.subuh.split(":")
            nextPrayerTotalSec = (parts[0].toInt() * 3600) + (parts[1].toInt() * 60) + (24 * 3600)
        }

        tvNextPrayerName.text = nextPrayer.first
        tvNextPrayerTime.text = nextPrayer.second

        val diffSec = nextPrayerTotalSec - currentTotalSec
        val hoursLeft = diffSec / 3600
        val minsLeft = (diffSec % 3600) / 60
        val secsLeft = diffSec % 60

        tvCountdown.text = String.format(Locale.getDefault(), "%02d:%02d:%02d", hoursLeft, minsLeft, secsLeft)

        // Render today's prayer schedule list dynamically
        renderTodayPrayerScheduleList(currentTotalSec, nextPrayer.first, activeDateKey, prayerTimes)
    }

    private fun renderTodayPrayerScheduleList(currentTotalSec: Int, nextPrayerName: String, activeDateKey: String, prayerTimes: List<Pair<String, String>>) {
        layoutPrayerListContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)

        for ((name, timeStr) in prayerTimes) {
            val parts = timeStr.split(":")
            val pHour = parts[0].toInt()
            val pMin = parts[1].toInt()
            val pTotalSec = (pHour * 3600) + (pMin * 60)

            val itemView = inflater.inflate(R.layout.item_prayer_normal, layoutPrayerListContainer, false)
            val cardView = itemView as CardView
            val tvName = itemView.findViewById<TextView>(R.id.tvPrayerName)
            val tvTime = itemView.findViewById<TextView>(R.id.tvPrayerTime)
            val tvLeftIcon = itemView.findViewById<TextView>(R.id.tvLeftIcon)
            val tvRightStatus = itemView.findViewById<TextView>(R.id.tvRightStatus)

            tvName.text = name
            tvTime.text = timeStr

            // 1. Left Indicator: Automatic based on active time

            if (pTotalSec < currentTotalSec) {

                // Prayer time has passed
                cardView.setCardBackgroundColor(
                    Color.parseColor("#F0F2E8")
                )

                tvLeftIcon?.text = "✅"

                tvName.setTextColor(
                    Color.parseColor("#A39C8B")
                )

                tvTime.setTextColor(
                    Color.parseColor("#A39C8B")
                )

            } else if (name == nextPrayerName) {

                // Next prayer - highlighted
                cardView.setCardBackgroundColor(
                    Color.parseColor("#EAF0DC")
                )

                tvLeftIcon?.text = "⏰"

                tvRightStatus?.text = "🔔"

                tvRightStatus?.setTextColor(
                    Color.parseColor("#8DA432")
                )

                tvName.setTextColor(
                    Color.parseColor("#365006")
                )

                tvName.setTypeface(null, Typeface.BOLD)

                tvTime.setTextColor(
                    Color.parseColor("#365006")
                )

            } else {

                // Upcoming prayer
                cardView.setCardBackgroundColor(
                    Color.parseColor("#FFFFFF")
                )

                tvLeftIcon?.text = "⏳"

                tvRightStatus?.text = "🔔"

                tvRightStatus?.setTextColor(
                    Color.parseColor("#8DA432")
                )

                tvName.setTextColor(
                    Color.parseColor("#361A03")
                )

                tvTime.setTextColor(
                    Color.parseColor("#365006")
                )
            }

            // 2. Right Indicator: Reads isChecked from database (Catatan Ibadah)
            val isChecked = SajdaDbRepository.isPrayerChecked(this, activeDateKey, name)
            if (isChecked) {
                tvRightStatus?.text = "✔ Selesai"

                tvRightStatus?.setTextColor(
                    Color.parseColor("#66812D")
                )
            }

            layoutPrayerListContainer.addView(itemView)
        }
    }

    override fun onResume() {
        super.onResume()
        if (DemoTimeManager.isDemoActive) {
            val (dh, dm) = DemoTimeManager.getDemoTime()
            customHour = dh
            customMinute = dm
            tvDemoBadge.text = String.format(Locale.getDefault(), "Demo: %02d:%02d ⏱️", dh, dm)
        } else {
            tvDemoBadge.text = "Atur Waktu Demo ⏱️"
        }

        val prefs = getSharedPreferences("sajda_prefs", MODE_PRIVATE)
        val savedLocation = prefs.getString("selected_location", "Bandung, Jawa Barat, Indonesia")
        findViewById<TextView>(R.id.tvLocationHeader).text = savedLocation

        clockHandler.post(clockRunnable)
    }

    override fun onPause() {
        super.onPause()
        clockHandler.removeCallbacks(clockRunnable)
    }
}
