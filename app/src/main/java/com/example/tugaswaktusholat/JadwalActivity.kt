package com.example.tugaswaktusholat

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.tugaswaktusholat.data.SajdaDbRepository
import com.example.tugaswaktusholat.utils.DemoTimeManager
import com.example.tugaswaktusholat.utils.PrayerTimeCalculator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class JadwalActivity : AppCompatActivity() {
    private lateinit var tabHarian: TextView
    private lateinit var tabMingguan: TextView
    private lateinit var tabBulanan: TextView
    private lateinit var layoutContainer: LinearLayout
    private lateinit var tvJadwalDateHeader: TextView
    private lateinit var tvJadwalTitleHeader: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_jadwal)

        tabHarian = findViewById(R.id.tabHarian)
        tabMingguan = findViewById(R.id.tabMingguan)
        tabBulanan = findViewById(R.id.tabBulanan)
        layoutContainer = findViewById(R.id.layoutJadwalListContainer)
        tvJadwalDateHeader = findViewById(R.id.tvJadwalDateHeader)

        tvJadwalTitleHeader = (tvJadwalDateHeader.parent as LinearLayout).getChildAt(0) as TextView

        val dateFormat = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID"))
        tvJadwalDateHeader.text = dateFormat.format(Date())

        tabHarian.setOnClickListener { selectTab(0) }
        tabMingguan.setOnClickListener { selectTab(1) }
        tabBulanan.setOnClickListener { selectTab(2) }

        selectTab(0)

        findViewById<LinearLayout>(R.id.navHome).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navJadwal).setOnClickListener { /* Already here */ }
        findViewById<LinearLayout>(R.id.navQibla).setOnClickListener {
            startActivity(Intent(this, QiblaActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navTracker).setOnClickListener {
            startActivity(Intent(this, TrackerActivity::class.java))
            finish()
        }
    }

    private fun selectTab(tabIndex: Int) {

        val activeTextColor = Color.parseColor("#365006")
        val inactiveTextColor = Color.parseColor("#756D5B")

        tabHarian.background = null
        tabMingguan.background = null
        tabBulanan.background = null

        tabHarian.setTextColor(inactiveTextColor)
        tabMingguan.setTextColor(inactiveTextColor)
        tabBulanan.setTextColor(inactiveTextColor)

        tabHarian.setTypeface(null, Typeface.NORMAL)
        tabMingguan.setTypeface(null, Typeface.NORMAL)
        tabBulanan.setTypeface(null, Typeface.NORMAL)

        when (tabIndex) {

            0 -> {
                tabHarian.setBackgroundResource(R.drawable.bg_jadwal_tab_active)
                tabHarian.setTextColor(activeTextColor)
                tabHarian.setTypeface(null, Typeface.BOLD)

                tvJadwalTitleHeader.text = "Jadwal Sholat Hari Ini"

                val dateFormat = SimpleDateFormat(
                    "EEEE, d MMMM yyyy",
                    Locale("id", "ID")
                )

                tvJadwalDateHeader.text = dateFormat.format(Date())

                loadHarianView()
            }

            1 -> {
                tabMingguan.setBackgroundResource(R.drawable.bg_jadwal_tab_active)
                tabMingguan.setTextColor(activeTextColor)
                tabMingguan.setTypeface(null, Typeface.BOLD)

                tvJadwalTitleHeader.text = "Jadwal Sholat Mingguan"
                tvJadwalDateHeader.text = "7 Hari ke Depan"

                loadMingguanView()
            }

            2 -> {
                tabBulanan.setBackgroundResource(R.drawable.bg_jadwal_tab_active)
                tabBulanan.setTextColor(activeTextColor)
                tabBulanan.setTypeface(null, Typeface.BOLD)

                tvJadwalTitleHeader.text = "Jadwal Sholat Bulanan"

                val monthFormat = SimpleDateFormat(
                    "MMMM yyyy",
                    Locale("id", "ID")
                )

                tvJadwalDateHeader.text = "Bulan ${monthFormat.format(Date())}"

                loadBulananView()
            }
        }
    }

    private fun loadHarianView() {
        layoutContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)

        val prefs = getSharedPreferences("sajda_prefs", MODE_PRIVATE)
        val lat = prefs.getFloat("latitude", -6.9175f).toDouble()
        val lon = prefs.getFloat("longitude", 107.6191f).toDouble()
        val calc = PrayerTimeCalculator.calculate(lat, lon)
        val prayerTimes = listOf(
            Pair("Subuh", calc.subuh),
            Pair("Dzuhur", calc.dzuhur),
            Pair("Ashar", calc.ashar),
            Pair("Maghrib", calc.maghrib),
            Pair("Isya", calc.isya)
        )

        val cal = Calendar.getInstance()
        val currentHour: Int
        val currentMin: Int
        val currentSec: Int

        if (DemoTimeManager.isDemoActive) {
            val (dh, dm) = DemoTimeManager.getDemoTime()
            currentHour = dh
            currentMin = dm
            currentSec = 0
        } else {
            currentHour = cal.get(Calendar.HOUR_OF_DAY)
            currentMin = cal.get(Calendar.MINUTE)
            currentSec = cal.get(Calendar.SECOND)
        }

        val currentTotalSec = (currentHour * 3600) + (currentMin * 60) + currentSec
        val dateKeyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayDateKey = dateKeyFormat.format(cal.time)

        var nextPrayerName = ""
        for ((name, timeStr) in prayerTimes) {
            val parts = timeStr.split(":")
            val pTotalSec = (parts[0].toInt() * 3600) + (parts[1].toInt() * 60)
            if (pTotalSec > currentTotalSec) {
                nextPrayerName = name
                break
            }
        }

        for ((name, timeStr) in prayerTimes) {
            val parts = timeStr.split(":")
            val pTotalSec = (parts[0].toInt() * 3600) + (parts[1].toInt() * 60)

            val itemView = inflater.inflate(R.layout.item_prayer_normal, layoutContainer, false)
            val cardView = itemView as CardView
            val tvName = itemView.findViewById<TextView>(R.id.tvPrayerName)
            val tvTime = itemView.findViewById<TextView>(R.id.tvPrayerTime)
            val tvLeftIcon = itemView.findViewById<TextView>(R.id.tvLeftIcon)
            val tvRightStatus = itemView.findViewById<TextView>(R.id.tvRightStatus)

            tvName.text = name
            tvTime.text = timeStr

            if (pTotalSec < currentTotalSec) {

                // Prayer time has passed
                cardView.setCardBackgroundColor(
                    Color.parseColor("#F0F2E8")
                )

                tvLeftIcon?.text = "✓"

                tvName.setTextColor(
                    Color.parseColor("#A39C8B")
                )

                tvTime.setTextColor(
                    Color.parseColor("#A39C8B")
                )

            } else if (name == nextPrayerName) {

                // Next prayer
                cardView.setCardBackgroundColor(
                    Color.parseColor("#EAF0DC")
                )

                tvLeftIcon?.text = "⏰"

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

                tvName.setTextColor(
                    Color.parseColor("#361A03")
                )

                tvTime.setTextColor(
                    Color.parseColor("#365006")
                )
            }

            val isChecked = SajdaDbRepository.isPrayerChecked(
                this,
                todayDateKey,
                name
            )

            if (isChecked) {

                tvRightStatus?.text = "✔ Selesai"

                tvRightStatus?.setTextColor(
                    Color.parseColor("#66812D")
                )

            } else {

                tvRightStatus?.text = "🔔"

                tvRightStatus?.setTextColor(
                    Color.parseColor("#8DA432")
                )
            }

            layoutContainer.addView(itemView)
        }
    }

    private fun loadMingguanView() {

        layoutContainer.removeAllViews()

        val prefs = getSharedPreferences("sajda_prefs", MODE_PRIVATE)

        val lat = prefs.getFloat("latitude", -6.9175f).toDouble()
        val lon = prefs.getFloat("longitude", 107.6191f).toDouble()

        val calendar = Calendar.getInstance()

        val dayFormat = SimpleDateFormat(
            "EEEE, d MMMM yyyy",
            Locale("id", "ID")
        )

        repeat(7) { dayIndex ->

            val dateStr = dayFormat.format(calendar.time)

            // Perhitungan waktu sholat tetap menggunakan fungsi asli
            val calc = PrayerTimeCalculator.calculate(
                lat,
                lon,
                calendar
            )

            calendar.add(Calendar.DATE, 1)

            // MAIN CARD
            val card = CardView(this).apply {

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, dp(13))
                }

                setCardBackgroundColor(
                    Color.parseColor("#FFFFFF")
                )

                radius = dp(18).toFloat()
                cardElevation = dp(2).toFloat()
            }

            // CARD CONTENT
            val content = LinearLayout(this).apply {

                orientation = LinearLayout.VERTICAL

                setPadding(
                    dp(15),
                    dp(15),
                    dp(15),
                    dp(15)
                )
            }

            // DATE HEADER
            val dateHeader = LinearLayout(this).apply {

                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
            }

            val tvDate = TextView(this).apply {

                text = dateStr.uppercase(Locale("id", "ID"))

                textSize = 11f

                setTextColor(
                    Color.parseColor("#365006")
                )

                setTypeface(null, Typeface.BOLD)

                includeFontPadding = false
            }

            dateHeader.addView(
                tvDate,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            val tvDayBadge = TextView(this).apply {

                text = "HARI ${dayIndex + 1}"

                textSize = 8f

                setTextColor(
                    Color.parseColor("#66812D")
                )

                setTypeface(null, Typeface.BOLD)

                background =
                    android.graphics.drawable.GradientDrawable().apply {
                        setColor(Color.parseColor("#EDF1E3"))
                        cornerRadius = dp(8).toFloat()
                    }

                setPadding(
                    dp(9),
                    dp(6),
                    dp(9),
                    dp(6)
                )
            }

            dateHeader.addView(tvDayBadge)

            content.addView(dateHeader)

            // DIVIDER
            val divider = android.view.View(this).apply {

                setBackgroundColor(
                    Color.parseColor("#E9ECDD")
                )
            }

            content.addView(
                divider,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                ).apply {
                    setMargins(0, dp(12), 0, dp(12))
                }
            )

            // PRAYER DATA
            val prayerItems = listOf(
                "Subuh" to calc.subuh,
                "Dzuhur" to calc.dzuhur,
                "Ashar" to calc.ashar,
                "Maghrib" to calc.maghrib,
                "Isya" to calc.isya
            )

            // TWO-COLUMN PRAYER GRID
            val prayerRows = prayerItems.chunked(2)

            prayerRows.forEachIndexed { rowIndex, rowItems ->

                val row = LinearLayout(this).apply {

                    orientation = LinearLayout.HORIZONTAL
                }

                rowItems.forEachIndexed { itemIndex, prayer ->

                    val cell = createPrayerTimeCell(
                        prayer.first,
                        prayer.second
                    )

                    val params = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )

                    if (itemIndex == 0) {
                        params.setMargins(0, 0, dp(5), 0)
                    } else {
                        params.setMargins(dp(5), 0, 0, 0)
                    }

                    row.addView(cell, params)
                }

                // Empty space for the last row
                if (rowItems.size == 1) {

                    row.addView(
                        android.view.View(this),
                        LinearLayout.LayoutParams(
                            0,
                            dp(1),
                            1f
                        ).apply {
                            setMargins(dp(5), 0, 0, 0)
                        }
                    )
                }

                content.addView(
                    row,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        if (rowIndex < prayerRows.size - 1) {
                            setMargins(0, 0, 0, dp(8))
                        }
                    }
                )
            }

            card.addView(content)

            layoutContainer.addView(card)
        }
    }

    private fun loadBulananView() {

        layoutContainer.removeAllViews()

        val prefs = getSharedPreferences("sajda_prefs", MODE_PRIVATE)

        val lat = prefs.getFloat("latitude", -6.9175f).toDouble()
        val lon = prefs.getFloat("longitude", 107.6191f).toDouble()

        val calendar = Calendar.getInstance()

        calendar.set(Calendar.DAY_OF_MONTH, 1)

        val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        val monthFormat = SimpleDateFormat(
            "d MMMM yyyy",
            Locale("id", "ID")
        )

        for (i in 1..maxDays) {

            val dateStr = monthFormat.format(calendar.time)

            // Perhitungan waktu sholat tetap menggunakan fungsi asli
            val calc = PrayerTimeCalculator.calculate(
                lat,
                lon,
                calendar
            )

            calendar.add(Calendar.DATE, 1)

            // MAIN CARD
            val card = CardView(this).apply {

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, dp(10))
                }

                setCardBackgroundColor(
                    Color.parseColor("#FFFFFF")
                )

                radius = dp(16).toFloat()
                cardElevation = dp(2).toFloat()
            }

            // CARD CONTENT
            val content = LinearLayout(this).apply {

                orientation = LinearLayout.VERTICAL

                setPadding(
                    dp(12),
                    dp(12),
                    dp(12),
                    dp(12)
                )
            }

            // DATE HEADER
            val tvDate = TextView(this).apply {

                text = dateStr.uppercase(Locale("id", "ID"))

                textSize = 11f

                setTextColor(
                    Color.parseColor("#365006")
                )

                setTypeface(null, Typeface.BOLD)

                includeFontPadding = false
            }

            content.addView(tvDate)

            // DIVIDER
            val divider = android.view.View(this).apply {

                setBackgroundColor(
                    Color.parseColor("#E9ECDD")
                )
            }

            content.addView(
                divider,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                ).apply {
                    setMargins(0, dp(9), 0, dp(9))
                }
            )

            // PRAYER DATA
            val prayerItems = listOf(
                "Subuh" to calc.subuh,
                "Dzuhur" to calc.dzuhur,
                "Ashar" to calc.ashar,
                "Maghrib" to calc.maghrib,
                "Isya" to calc.isya
            )

            // FIVE-COLUMN PRAYER LAYOUT
            val prayerRow = LinearLayout(this).apply {

                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
            }

            prayerItems.forEach { prayer ->

                val cell = createPrayerTimeCell(
                    prayer.first,
                    prayer.second,
                    compact = true
                )

                val params = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    setMargins(dp(2), 0, dp(2), 0)
                }

                prayerRow.addView(cell, params)
            }

            content.addView(prayerRow)

            card.addView(content)

            layoutContainer.addView(card)
        }
    }

    private fun createPrayerTimeCell(
        label: String,
        time: String,
        compact: Boolean = false
    ): LinearLayout {

        val cell = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            gravity = android.view.Gravity.CENTER

            background =
                android.graphics.drawable.GradientDrawable().apply {

                    shape =
                        android.graphics.drawable.GradientDrawable.RECTANGLE

                    setColor(
                        Color.parseColor(
                            if (compact) "#F5F6F0" else "#F0F3E8"
                        )
                    )

                    setCornerRadius(
                        dp(if (compact) 9 else 11).toFloat()
                    )

                    setStroke(
                        dp(1),
                        Color.parseColor("#E6EBDD")
                    )
                }

            setPadding(
                dp(if (compact) 2 else 8),
                dp(if (compact) 8 else 10),
                dp(if (compact) 2 else 8),
                dp(if (compact) 8 else 10)
            )
        }

        // PRAYER NAME
        val tvLabel = TextView(this).apply {

            text = label

            textSize = if (compact) 8f else 10f

            setTextColor(
                Color.parseColor("#756D5B")
            )

            gravity = android.view.Gravity.CENTER

            maxLines = 1

            includeFontPadding = false
        }

        // PRAYER TIME
        val tvTime = TextView(this).apply {

            text = time

            textSize = if (compact) 9.5f else 13f

            setTextColor(
                Color.parseColor("#365006")
            )

            setTypeface(null, Typeface.BOLD)

            gravity = android.view.Gravity.CENTER

            includeFontPadding = false

            setPadding(
                0,
                dp(5),
                0,
                0
            )
        }

        cell.addView(tvLabel)

        cell.addView(tvTime)

        return cell
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onResume() {
        super.onResume()
        if (tabHarian.background != null) {
            loadHarianView()
        }
    }
}
