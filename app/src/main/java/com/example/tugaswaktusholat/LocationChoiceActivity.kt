package com.example.tugaswaktusholat

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.tugaswaktusholat.utils.CountryTranslator
import java.util.Locale

class LocationChoiceActivity : AppCompatActivity() {
    private val LOCATION_PERMISSION_REQUEST_CODE = 1002

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_location_choice)

        findViewById<ImageView>(R.id.btnBackChoice).setOnClickListener {
            finish()
        }

        // Option 1: Otomatis (GPS)
        findViewById<CardView>(R.id.cardAutomatic).setOnClickListener {
            detectGpsAndSave()
        }

        // Option 2: Manual (Pilih dari peta / LocationActivity)
        findViewById<CardView>(R.id.cardManual).setOnClickListener {
            startActivity(Intent(this, LocationActivity::class.java))
        }
    }

    private fun detectGpsAndSave() {
        try {
            val hasFine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val hasCoarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

            if (!hasFine && !hasCoarse) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                    LOCATION_PERMISSION_REQUEST_CODE
                )
            } else {
                fetchGpsAndSaveLocation()
            }
        } catch (t: Throwable) {
            showManualCityFallbackDialog()
        }
    }

    private fun fetchGpsAndSaveLocation() {
        try {
            val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
            val hasFine = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val hasCoarse = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

            var bestLocation: Location? = null
            try {
                val locationGPS = if (hasFine) locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER) else null
                val locationNetwork = if (hasCoarse) locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) else null
                bestLocation = locationGPS ?: locationNetwork
            } catch (secEx: SecurityException) {
                bestLocation = null
            }

            var locationName = "Bandung, Jawa Barat, Indonesia"
            var lat = -6.9175
            var lon = 107.6191

            if (bestLocation != null) {
                lat = bestLocation.latitude
                lon = bestLocation.longitude
                try {
                    val geocoder = Geocoder(this, Locale("id", "ID"))
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(lat, lon, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val address = addresses[0]
                        val city = address.subAdminArea ?: address.locality ?: address.featureName ?: "Bandung"
                        val province = address.adminArea ?: "Jawa Barat"
                        val rawCountry = address.countryName ?: "Indonesia"
                        val country = CountryTranslator.translate(rawCountry)
                        locationName = listOf(city, province, country).filter { it.isNotEmpty() }.joinToString(", ")
                    }
                } catch (e: Exception) {
                    locationName = "Bandung, Jawa Barat, Indonesia"
                }
            }

            val prefs = getSharedPreferences("sajda_prefs", MODE_PRIVATE)
            prefs.edit()
                .putString("selected_location", locationName)
                .putFloat("latitude", lat.toFloat())
                .putFloat("longitude", lon.toFloat())
                .apply()

            Toast.makeText(this, "Lokasi otomatis terdeteksi: $locationName", Toast.LENGTH_LONG).show()
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        } catch (t: Throwable) {
            showManualCityFallbackDialog()
        }
    }

    private fun showManualCityFallbackDialog() {
        val cities = arrayOf(
            "Banjar, Jawa Barat, Indonesia",
            "Bandung, Jawa Barat, Indonesia",
            "Jakarta Pusat, DKI Jakarta, Indonesia",
            "Surabaya, Jawa Timur, Indonesia",
            "Yogyakarta, DI Yogyakarta, Indonesia",
            "Semarang, Jawa Tengah, Indonesia",
            "Medan, Sumatera Utara, Indonesia",
            "Makassar, Sulawesi Selatan, Indonesia"
        )

        try {
            AlertDialog.Builder(this)
                .setTitle("Pilih Kota Alternatif")
                .setMessage("GPS gagal terdeteksi atau izin ditolak. Silakan pilih kota Anda secara manual:")
                .setItems(cities) { _, which ->
                    val chosenCity = cities[which]
                    val prefs = getSharedPreferences("sajda_prefs", MODE_PRIVATE)
                    prefs.edit()
                        .putString("selected_location", chosenCity)
                        .putFloat("latitude", -6.9175f)
                        .putFloat("longitude", 107.6191f)
                        .apply()

                    Toast.makeText(this, "Lokasi diatur ke: $chosenCity", Toast.LENGTH_LONG).show()
                    val intent = Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        } catch (dialogEx: Throwable) {
            Toast.makeText(this, "Gagal menampilkan dialog kota.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchGpsAndSaveLocation()
            } else {
                Toast.makeText(this, "Izin lokasi ditolak. Silakan pilih kota manual.", Toast.LENGTH_SHORT).show()
                showManualCityFallbackDialog()
            }
        }
    }
}
