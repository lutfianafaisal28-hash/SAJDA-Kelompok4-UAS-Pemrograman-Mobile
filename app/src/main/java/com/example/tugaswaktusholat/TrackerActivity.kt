package com.example.tugaswaktusholat

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.CheckBox
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.tugaswaktusholat.data.SajdaDbRepository
import com.example.tugaswaktusholat.utils.DemoTimeManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TrackerActivity : AppCompatActivity() {

    private lateinit var layoutCalendarDays: LinearLayout
    private lateinit var horizontalCalendarScroll: HorizontalScrollView
    private lateinit var layoutPrayerChecklistContainer: LinearLayout

    private lateinit var tvSelectedDateLabel: TextView
    private lateinit var tvTrackerMonthTitle: TextView
    private lateinit var tvStatsFraction: TextView
    private lateinit var tvStatsPercentage: TextView

    private val prayerTimesMap = mapOf(
        "Subuh" to "04:12",
        "Dzuhur" to "11:45",
        "Ashar" to "15:05",
        "Maghrib" to "17:52",
        "Isya" to "19:02"
    )

    private val prayers = listOf(
        "Subuh",
        "Dzuhur",
        "Ashar",
        "Maghrib",
        "Isya"
    )

    private var selectedDateStr = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_tracker)

        layoutCalendarDays = findViewById(R.id.layoutCalendarDays)

        horizontalCalendarScroll =
            findViewById(R.id.horizontalCalendarScroll)

        layoutPrayerChecklistContainer =
            findViewById(R.id.layoutPrayerChecklistContainer)

        tvSelectedDateLabel = findViewById(R.id.tvSelectedDateLabel)

        tvTrackerMonthTitle = findViewById(R.id.tvTrackerMonthTitle)

        tvStatsFraction = findViewById(R.id.tvStatsFraction)

        tvStatsPercentage = findViewById(R.id.tvStatsPercentage)


        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        selectedDateStr = dateFormat.format(Date())

        updateSelectedDateLabel(selectedDateStr)

        setupHorizontalCalendar()

        loadPrayerChecklist(selectedDateStr)

        updateMonthlyStats()


        // BOTTOM NAVIGATION

        findViewById<LinearLayout>(R.id.navHome).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.navJadwal).setOnClickListener {
            startActivity(Intent(this, JadwalActivity::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.navQibla).setOnClickListener {
            startActivity(Intent(this, QiblaActivity::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.navTracker).setOnClickListener {
            // Already here
        }
    }


    // =====================================================
    // HORIZONTAL CALENDAR
    // =====================================================

    private fun setupHorizontalCalendar() {

        layoutCalendarDays.removeAllViews()

        val tempCal = Calendar.getInstance()

        tempCal.set(Calendar.DAY_OF_MONTH, 1)

        val maxDays = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        val displayFormat = SimpleDateFormat(
            "d",
            Locale("id", "ID")
        )

        val dayNameFormat = SimpleDateFormat(
            "E",
            Locale("id", "ID")
        )

        val monthFormat = SimpleDateFormat(
            "MMMM yyyy",
            Locale("id", "ID")
        )

        tvTrackerMonthTitle.text =
            monthFormat.format(tempCal.time).replaceFirstChar {
                it.uppercase(Locale("id", "ID"))
            }


        for (i in 1..maxDays) {

            val dateKey = dateFormat.format(tempCal.time)

            val dayNum = displayFormat.format(tempCal.time)

            val dayName = dayNameFormat.format(tempCal.time)

            val isSelected = (dateKey == selectedDateStr)


            // DAY CARD

            val dayCard = LinearLayout(this).apply {

                orientation = LinearLayout.VERTICAL

                gravity = Gravity.CENTER

                setPadding(
                    dp(8),
                    dp(9),
                    dp(8),
                    dp(9)
                )

                background = GradientDrawable().apply {

                    shape = GradientDrawable.RECTANGLE

                    cornerRadius = dp(14).toFloat()

                    setColor(
                        Color.parseColor(
                            if (isSelected) "#365006"
                            else "#F0F3E8"
                        )
                    )

                    setStroke(
                        dp(1),
                        Color.parseColor(
                            if (isSelected) "#D4AF37"
                            else "#E6EBDD"
                        )
                    )
                }

                layoutParams = LinearLayout.LayoutParams(
                    dp(54),
                    dp(66)
                ).apply {

                    setMargins(
                        dp(4),
                        0,
                        dp(4),
                        0
                    )
                }

                setOnClickListener {

                    selectedDateStr = dateKey

                    updateSelectedDateLabel(dateKey)

                    setupHorizontalCalendar()

                    loadPrayerChecklist(selectedDateStr)
                }
            }


            // DAY NAME

            val tvDayName = TextView(this).apply {

                text = dayName

                textSize = 10f

                setTextColor(
                    Color.parseColor(
                        if (isSelected) "#DCE5CB"
                        else "#858B76"
                    )
                )

                gravity = Gravity.CENTER

                includeFontPadding = false
            }

            dayCard.addView(tvDayName)


            // DAY NUMBER

            val tvDayNum = TextView(this).apply {

                text = dayNum

                textSize = 17f

                setTypeface(
                    null,
                    Typeface.BOLD
                )

                setTextColor(
                    Color.parseColor(
                        if (isSelected) "#FFFFFF"
                        else "#365006"
                    )
                )

                gravity = Gravity.CENTER

                includeFontPadding = false

                setPadding(
                    0,
                    dp(5),
                    0,
                    0
                )
            }

            dayCard.addView(tvDayNum)

            layoutCalendarDays.addView(dayCard)

            tempCal.add(Calendar.DATE, 1)
        }


        // AUTOMATICALLY SCROLL TO SELECTED DATE

        val selectedDay = selectedDateStr
            .substringAfterLast("-")
            .toIntOrNull() ?: 1

        val selectedIndex = (selectedDay - 1).coerceAtLeast(0)

        layoutCalendarDays.post {

            val selectedView =
                layoutCalendarDays.getChildAt(selectedIndex)

            selectedView?.let {

                horizontalCalendarScroll.post {

                    val targetX = (
                            it.left -
                                    (horizontalCalendarScroll.width - it.width) / 2
                            ).coerceAtLeast(0)

                    horizontalCalendarScroll.smoothScrollTo(
                        targetX,
                        0
                    )
                }
            }
        }
    }


    // =====================================================
    // SELECTED DATE LABEL
    // =====================================================

    private fun updateSelectedDateLabel(dateKey: String) {

        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        val displayFormat = SimpleDateFormat(
            "EEEE, d MMMM yyyy",
            Locale("id", "ID")
        )

        val parsedDate = dateFormat.parse(dateKey)

        val displayDate = parsedDate?.let {
            displayFormat.format(it)
        } ?: dateKey

        tvSelectedDateLabel.text =
            "Checklist sholat • $displayDate"
    }


    // =====================================================
    // PRAYER CHECKLIST
    // =====================================================

    private fun loadPrayerChecklist(dateKey: String) {

        layoutPrayerChecklistContainer.removeAllViews()

        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        val todayDateKey = dateFormat.format(Date())


        // DETERMINE CURRENT TIME

        val cal = Calendar.getInstance()

        val currentHour: Int
        val currentMin: Int

        if (DemoTimeManager.isDemoActive) {

            val (dh, dm) = DemoTimeManager.getDemoTime()

            currentHour = dh
            currentMin = dm

        } else {

            currentHour = cal.get(Calendar.HOUR_OF_DAY)

            currentMin = cal.get(Calendar.MINUTE)
        }

        val currentActiveTotalSec =
            (currentHour * 3600) + (currentMin * 60)


        for (prayer in prayers) {

            val timeStr = prayerTimesMap[prayer] ?: "00:00"

            val parts = timeStr.split(":")

            val pTotalSec =
                (parts[0].toInt() * 3600) +
                        (parts[1].toInt() * 60)

            val isToday = (dateKey == todayDateKey)

            val isTimePassed = (pTotalSec <= currentActiveTotalSec)


            // AUTO-UNCHECK IF PRAYER TIME HAS NOT ARRIVED

            if (isToday && !isTimePassed) {

                if (
                    SajdaDbRepository.isPrayerChecked(
                        this,
                        dateKey,
                        prayer
                    )
                ) {

                    SajdaDbRepository.setPrayerChecked(
                        this,
                        dateKey,
                        prayer,
                        false
                    )
                }
            }


            val isChecked = SajdaDbRepository.isPrayerChecked(
                this,
                dateKey,
                prayer
            )

            val isEnabled = isToday && isTimePassed


            // PRAYER CARD

            val card = CardView(this).apply {

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {

                    setMargins(
                        0,
                        0,
                        0,
                        dp(10)
                    )
                }

                setCardBackgroundColor(
                    Color.parseColor("#FFFFFF")
                )

                radius = dp(17).toFloat()

                cardElevation = dp(2).toFloat()

                alpha = if (isEnabled) 1.0f else 0.6f
            }


            // CARD CONTENT

            val layout = LinearLayout(this).apply {

                orientation = LinearLayout.HORIZONTAL

                gravity = Gravity.CENTER_VERTICAL

                setPadding(
                    dp(14),
                    dp(12),
                    dp(14),
                    dp(12)
                )
            }


            // PRAYER ICON

            val prayerIcon = TextView(this).apply {

                text = "🕌"

                textSize = 17f

                gravity = Gravity.CENTER

                background = GradientDrawable().apply {

                    shape = GradientDrawable.OVAL

                    setColor(
                        Color.parseColor("#EDF1E3")
                    )
                }

                layoutParams = LinearLayout.LayoutParams(
                    dp(42),
                    dp(42)
                ).apply {

                    marginEnd = dp(12)
                }
            }

            layout.addView(prayerIcon)


            // PRAYER INFORMATION

            val prayerInfo = LinearLayout(this).apply {

                orientation = LinearLayout.VERTICAL

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }


            // PRAYER NAME

            val tvPrayer = TextView(this).apply {

                text = prayer

                textSize = 14f

                setTextColor(
                    Color.parseColor("#365006")
                )

                setTypeface(
                    null,
                    Typeface.BOLD
                )

                includeFontPadding = false
            }

            prayerInfo.addView(tvPrayer)


            // PRAYER TIME

            val tvPrayerTime = TextView(this).apply {

                text = "Pukul $timeStr"

                textSize = 11f

                setTextColor(
                    Color.parseColor("#858B76")
                )

                setPadding(
                    0,
                    dp(4),
                    0,
                    0
                )

                includeFontPadding = false
            }

            prayerInfo.addView(tvPrayerTime)

            layout.addView(prayerInfo)


            // CHECKBOX

            val checkBox = CheckBox(this).apply {

                this.isChecked = isChecked

                this.isEnabled = isEnabled

                buttonTintList = ColorStateList.valueOf(
                    Color.parseColor("#8DA432")
                )

                setOnCheckedChangeListener { _, checked ->

                    if (isEnabled) {

                        SajdaDbRepository.setPrayerChecked(
                            context,
                            dateKey,
                            prayer,
                            checked
                        )

                        updateMonthlyStats()

                        Toast.makeText(
                            context,
                            "$prayer tanggal $dateKey ${
                                if (checked) "dicatat selesai"
                                else "dibatalkan"
                            }",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            layout.addView(checkBox)


            // FEEDBACK WHEN CLICKING LOCKED ITEMS

            card.setOnClickListener {

                if (!isEnabled) {

                    if (dateKey < todayDateKey) {

                        Toast.makeText(
                            this,
                            "Riwayat tanggal sebelumnya tidak dapat diubah",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {

                        Toast.makeText(
                            this,
                            "Belum memasuki waktu sholat $prayer",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }


            checkBox.setOnClickListener {

                if (!isEnabled) {

                    if (dateKey < todayDateKey) {

                        Toast.makeText(
                            this,
                            "Riwayat tanggal sebelumnya tidak dapat diubah",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {

                        Toast.makeText(
                            this,
                            "Belum memasuki waktu sholat $prayer",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }


            card.addView(layout)

            layoutPrayerChecklistContainer.addView(card)
        }
    }


    // =====================================================
    // MONTHLY STATISTICS
    // =====================================================

    private fun updateMonthlyStats() {

        val (completed, totalPossible) =
            SajdaDbRepository.getMonthlyCompletedCount(this, "")

        tvStatsFraction.text = "$completed / $totalPossible"

        val percent =
            if (totalPossible > 0) {
                (completed * 100) / totalPossible
            } else {
                0
            }

        tvStatsPercentage.text = "$percent%"
    }


    // =====================================================
    // DP CONVERTER
    // =====================================================

    private fun dp(value: Int): Int {

        return (
                value * resources.displayMetrics.density
                ).toInt()
    }


    // =====================================================
    // ACTIVITY LIFECYCLE
    // =====================================================

    override fun onResume() {

        super.onResume()

        loadPrayerChecklist(selectedDateStr)

        updateMonthlyStats()
    }
}