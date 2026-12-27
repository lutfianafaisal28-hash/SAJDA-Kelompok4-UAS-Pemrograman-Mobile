package com.example.tugaswaktusholat

import android.content.Intent
import android.location.Geocoder
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.example.tugaswaktusholat.utils.CountryTranslator
import java.util.Locale

class LocationActivity : AppCompatActivity() {

    private lateinit var webViewMap: WebView
    private lateinit var tvCoordinatesBadge: TextView

    private var currentLat = -6.9175
    private var currentLng = 107.6191

    private var selectedLocationName =
        "Indonesia, Bandung, Jawa Barat"


    // ==========================================
    // ANDROID BRIDGE
    // ==========================================

    inner class AndroidBridge {

        @JavascriptInterface
        fun onLocationChanged(lat: Double, lng: Double) {

            currentLat = lat
            currentLng = lng

            try {

                val geocoder = Geocoder(
                    this@LocationActivity,
                    Locale("id", "ID")
                )

                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lng, 1)

                if (!addresses.isNullOrEmpty()) {

                    val address = addresses[0]

                    val country = CountryTranslator.translate(
                        address.countryName ?: "Indonesia"
                    )

                    val district =
                        address.subLocality
                            ?: address.featureName
                            ?: ""

                    val city =
                        address.locality
                            ?: address.subAdminArea
                            ?: ""

                    val province = address.adminArea ?: ""

                    val parts = listOf(
                        country,
                        district,
                        city,
                        province
                    ).filter {
                        it.isNotEmpty()
                    }.distinct()

                    selectedLocationName =
                        if (parts.isNotEmpty()) {
                            parts.joinToString(", ")
                        } else {
                            "Indonesia, Bandung, Jawa Barat"
                        }
                }

            } catch (e: Exception) {
                // Keep default location
            }

            runOnUiThread {

                tvCoordinatesBadge.text =
                    "Wilayah: $selectedLocationName\n" +
                            "(Lat: ${String.format(Locale.getDefault(), "%.4f", lat)}, " +
                            "Long: ${String.format(Locale.getDefault(), "%.4f", lng)})"

            }
        }


        // ==========================================
        // DETAILED LOCATION
        // ==========================================

        @JavascriptInterface
        fun onDetailedLocation(
            lat: Double,
            lng: Double,
            country: String,
            state: String,
            city: String,
            suburb: String
        ) {

            currentLat = lat
            currentLng = lng

            val translatedCountry =
                CountryTranslator.translate(
                    country.ifEmpty { "Indonesia" }
                )

            val district = suburb.ifEmpty { city }
            val province = state.ifEmpty { city }

            val parts = listOf(
                translatedCountry,
                district,
                province
            ).filter {
                it.isNotEmpty()
            }.distinct()

            selectedLocationName =
                if (parts.isNotEmpty()) {
                    parts.joinToString(", ")
                } else {
                    "Jepang, Chiyoda City, Tokyo"
                }

            runOnUiThread {

                tvCoordinatesBadge.text =
                    "Wilayah: $selectedLocationName\n" +
                            "(Lat: ${String.format(Locale.getDefault(), "%.4f", lat)}, " +
                            "Long: ${String.format(Locale.getDefault(), "%.4f", lng)})"

            }
        }


        // ==========================================
        // SEARCH FALLBACK
        // ==========================================

        @JavascriptInterface
        fun onSearchFallback(query: String) {

            runOnUiThread {

                try {

                    val geocoder = Geocoder(
                        this@LocationActivity,
                        Locale("id", "ID")
                    )

                    @Suppress("DEPRECATION")
                    val addresses =
                        geocoder.getFromLocationName(query, 1)

                    if (!addresses.isNullOrEmpty()) {

                        val address = addresses[0]

                        currentLat = address.latitude
                        currentLng = address.longitude

                        val country = CountryTranslator.translate(
                            address.countryName ?: "Indonesia"
                        )

                        val district =
                            address.subLocality
                                ?: address.subAdminArea
                                ?: query

                        val province = address.adminArea ?: ""

                        selectedLocationName = listOf(
                            country,
                            district,
                            province
                        ).filter {
                            it.isNotEmpty()
                        }.distinct().joinToString(", ")

                        webViewMap.evaluateJavascript(
                            "flyToLocation($currentLat, $currentLng);",
                            null
                        )

                        Toast.makeText(
                            this@LocationActivity,
                            "Ditemukan: $selectedLocationName",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {

                        Toast.makeText(
                            this@LocationActivity,
                            "Lokasi '$query' tidak ditemukan.",
                            Toast.LENGTH_SHORT
                        ).show()

                    }

                } catch (e: Exception) {

                    Toast.makeText(
                        this@LocationActivity,
                        "Pencarian gagal.",
                        Toast.LENGTH_SHORT
                    ).show()

                }
            }
        }
    }


    // ==========================================
    // ON CREATE
    // ==========================================

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_location)


        // Initialize Views

        webViewMap = findViewById(R.id.webViewMap)

        tvCoordinatesBadge =
            findViewById(R.id.tvCoordinatesBadge)

        val btnSaveLocation =
            findViewById<Button>(R.id.btnSaveLocation)

        val btnBackLocation =
            findViewById<ImageView>(R.id.btnBackLocation)


        // ==========================================
        // BACK BUTTON
        // ==========================================

        btnBackLocation.setOnClickListener {

            onBackPressedDispatcher.onBackPressed()

        }


        // ==========================================
        // WEBVIEW SETUP
        // ==========================================

        webViewMap.webViewClient = WebViewClient()

        val webSettings: WebSettings = webViewMap.settings

        webSettings.javaScriptEnabled = true
        webSettings.domStorageEnabled = true

        webViewMap.addJavascriptInterface(
            AndroidBridge(),
            "AndroidBridge"
        )

        webViewMap.loadUrl(
            "file:///android_asset/map.html"
        )


        // ==========================================
        // HANDLE BACK PRESS
        // ==========================================

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (webViewMap.canGoBack()) {

                        webViewMap.goBack()

                    } else {

                        finish()

                    }
                }
            }
        )


        // ==========================================
        // SAVE LOCATION
        // ==========================================

        btnSaveLocation.setOnClickListener {

            // Save to SharedPreferences

            val prefs = getSharedPreferences(
                "sajda_prefs",
                MODE_PRIVATE
            )

            prefs.edit()
                .putString(
                    "selected_location",
                    selectedLocationName
                )
                .putFloat(
                    "latitude",
                    currentLat.toFloat()
                )
                .putFloat(
                    "longitude",
                    currentLng.toFloat()
                )
                .apply()


            Toast.makeText(
                this,
                "Lokasi disimpan: $selectedLocationName",
                Toast.LENGTH_LONG
            ).show()


            // Navigate to MainActivity

            val intent = Intent(
                this,
                MainActivity::class.java
            ).apply {

                flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_NEW_TASK

            }

            startActivity(intent)

            finish()

        }
    }
}