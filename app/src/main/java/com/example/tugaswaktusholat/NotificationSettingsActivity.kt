package com.example.tugaswaktusholat

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.tugaswaktusholat.utils.NotificationHelper

class NotificationSettingsActivity : AppCompatActivity() {

    private val NOTIFICATION_PERMISSION_REQUEST_CODE = 1003

    private lateinit var switch10Min: Switch
    private lateinit var switchOnTime: Switch
    private lateinit var switchAzan: Switch
    private lateinit var switchSilent: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification_settings)

        // =====================================
        // TOMBOL KEMBALI
        // =====================================

        findViewById<View>(R.id.btnBackNotification).setOnClickListener {
            finish()
        }

        // =====================================
        // CEK IZIN NOTIFIKASI
        // =====================================

        checkNotificationPermission()

        val prefs = getSharedPreferences("sajda_prefs", MODE_PRIVATE)

        // =====================================
        // INISIALISASI SWITCH
        // =====================================

        @Suppress("UseSwitchCompatOrMaterialXml")
        switch10Min = findViewById(R.id.switch10Min)

        @Suppress("UseSwitchCompatOrMaterialXml")
        switchOnTime = findViewById(R.id.switchOnTime)

        @Suppress("UseSwitchCompatOrMaterialXml")
        switchAzan = findViewById(R.id.switchAzan)

        @Suppress("UseSwitchCompatOrMaterialXml")
        switchSilent = findViewById(R.id.switchSilent)

        // =====================================
        // MEMUAT STATUS PENGATURAN TERSIMPAN
        // =====================================

        switch10Min.isChecked =
            prefs.getBoolean("notif_10min", true)

        switchOnTime.isChecked =
            prefs.getBoolean("notif_ontime", true)

        switchAzan.isChecked =
            prefs.getBoolean("notif_azan", true)

        switchSilent.isChecked =
            prefs.getBoolean("notif_silent", false)

        updateSwitchStates(switchSilent.isChecked)

        // =====================================
        // PENGINGAT 10 MENIT SEBELUM ADZAN
        // =====================================

        switch10Min.setOnCheckedChangeListener { _, isChecked ->

            prefs.edit()
                .putBoolean("notif_10min", isChecked)
                .apply()

            Toast.makeText(
                this,
                if (isChecked)
                    "Pengingat 10 menit sebelum adzan diaktifkan"
                else
                    "Pengingat 10 menit dinonaktifkan",
                Toast.LENGTH_SHORT
            ).show()
        }

        // =====================================
        // PENGINGAT WAKTU SHOLAT
        // =====================================

        switchOnTime.setOnCheckedChangeListener { _, isChecked ->

            prefs.edit()
                .putBoolean("notif_ontime", isChecked)
                .apply()

            Toast.makeText(
                this,
                if (isChecked)
                    "Pengingat waktu sholat diaktifkan"
                else
                    "Pengingat waktu sholat dinonaktifkan",
                Toast.LENGTH_SHORT
            ).show()
        }

        // =====================================
        // SUARA ADZAN
        // =====================================

        switchAzan.setOnCheckedChangeListener { _, isChecked ->

            if (isChecked) {

                // Matikan mode senyap
                switchSilent.isChecked = false

                prefs.edit()
                    .putBoolean("notif_silent", false)
                    .apply()

                updateSwitchStates(false)
            }

            prefs.edit()
                .putBoolean("notif_azan", isChecked)
                .apply()

            Toast.makeText(
                this,
                if (isChecked)
                    "Suara Azan diaktifkan"
                else
                    "Suara Azan dinonaktifkan",
                Toast.LENGTH_SHORT
            ).show()
        }

        // =====================================
        // MODE SENYAP
        // =====================================

        switchSilent.setOnCheckedChangeListener { _, isChecked ->

            if (isChecked) {

                // Matikan suara adzan
                switchAzan.isChecked = false

                prefs.edit()
                    .putBoolean("notif_azan", false)
                    .apply()
            }

            prefs.edit()
                .putBoolean("notif_silent", isChecked)
                .apply()

            updateSwitchStates(isChecked)

            Toast.makeText(
                this,
                if (isChecked)
                    "Mode Senyap diaktifkan (Notifikasi tetap muncul tanpa suara adzan)"
                else
                    "Mode Senyap dinonaktifkan",
                Toast.LENGTH_SHORT
            ).show()
        }

        // =====================================
        // TES NOTIFIKASI BIASA
        // =====================================

        findViewById<Button>(R.id.btnTestNotifBiasa)
            .setOnClickListener {

                NotificationHelper.showPrayerNotification(
                    this,
                    "Pengingat",
                    "11:45",
                    isSubuh = false,
                    playAudio = false
                )

                Toast.makeText(
                    this,
                    "Tes Notif Biasa dikirim (Suara Sistem) 🔔",
                    Toast.LENGTH_SHORT
                ).show()
            }

        // =====================================
        // TES ADZAN SUBUH
        // =====================================

        findViewById<Button>(R.id.btnTestAdzanSubuh)
            .setOnClickListener {

                val isSilent = switchSilent.isChecked
                val playAudio = !isSilent

                NotificationHelper.showPrayerNotification(
                    this,
                    "Subuh",
                    "04:12",
                    isSubuh = true,
                    playAudio = playAudio
                )

                if (isSilent) {

                    Toast.makeText(
                        this,
                        "Notifikasi Subuh dikirim dalam Mode Senyap (Tanpa suara adzan) 🔕",
                        Toast.LENGTH_LONG
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Tes Notif Adzan Subuh diputar (R.raw.adzan_subuh) 🕌",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        // =====================================
        // TES ADZAN UMUM
        // =====================================

        findViewById<Button>(R.id.btnTestAdzanUmum)
            .setOnClickListener {

                val isSilent = switchSilent.isChecked
                val playAudio = !isSilent

                NotificationHelper.showPrayerNotification(
                    this,
                    "Dzuhur",
                    "11:45",
                    isSubuh = false,
                    playAudio = playAudio
                )

                if (isSilent) {

                    Toast.makeText(
                        this,
                        "Notifikasi Dzuhur dikirim dalam Mode Senyap (Tanpa suara adzan) 🔕",
                        Toast.LENGTH_LONG
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Tes Notif Adzan Umum diputar (R.raw.adzan_umum) 🕌",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        // =====================================
        // HENTIKAN AUDIO ADZAN
        // =====================================

        findViewById<Button>(R.id.btnStopAudio)
            .setOnClickListener {

                NotificationHelper.stopAudio()

                Toast.makeText(
                    this,
                    "Suara Azan dihentikan",
                    Toast.LENGTH_SHORT
                ).show()
            }

        // =====================================
        // BOTTOM NAVIGATION
        // =====================================

        findViewById<LinearLayout>(R.id.navHome)
            .setOnClickListener {

                startActivity(
                    Intent(this, MainActivity::class.java)
                )

                finish()
            }

        findViewById<LinearLayout>(R.id.navJadwal)
            .setOnClickListener {

                startActivity(
                    Intent(this, JadwalActivity::class.java)
                )

                finish()
            }

        findViewById<LinearLayout>(R.id.navQibla)
            .setOnClickListener {

                startActivity(
                    Intent(this, QiblaActivity::class.java)
                )

                finish()
            }

        findViewById<LinearLayout>(R.id.navTracker)
            .setOnClickListener {

                startActivity(
                    Intent(this, TrackerActivity::class.java)
                )

                finish()
            }
    }

    // =====================================
    // CEK IZIN NOTIFIKASI ANDROID 13+
    // =====================================

    private fun checkNotificationPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }
    }

    // =====================================
    // HASIL PERMINTAAN IZIN NOTIFIKASI
    // =====================================

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {

            if (
                grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {

                Toast.makeText(
                    this,
                    "Izin notifikasi diberikan.",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                Toast.makeText(
                    this,
                    "Izin notifikasi ditolak. Notifikasi mungkin tidak muncul di panel.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =====================================
    // UPDATE STATUS SWITCH MODE SENYAP
    // =====================================

    private fun updateSwitchStates(isSilentActive: Boolean) {

        if (isSilentActive) {

            switchAzan.isEnabled = false
            switchAzan.alpha = 0.5f

        } else {

            switchAzan.isEnabled = true
            switchAzan.alpha = 1.0f
        }
    }

    // =====================================
    // HENTIKAN AUDIO SAAT ACTIVITY DITUTUP
    // =====================================

    override fun onPause() {
        super.onPause()
        NotificationHelper.stopAudio()
    }

    override fun onDestroy() {
        super.onDestroy()
        NotificationHelper.stopAudio()
    }
}