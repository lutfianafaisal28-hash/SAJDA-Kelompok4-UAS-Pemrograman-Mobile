package com.example.tugaswaktusholat

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat
import kotlin.math.*

class QiblaActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var magnetometer: Sensor? = null

    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasGeomagnetic = false

    private lateinit var compassRotatingContainer: FrameLayout
    private lateinit var tvQiblaDegree: TextView
    private lateinit var tvQiblaCardinal: TextView
    private lateinit var tvQiblaDistance: TextView
    private lateinit var tvQiblaStatus: TextView
    private lateinit var tvQiblaLocation: TextView

    private var qiblaBearing = 294.0
    private var distanceKm = 7844.0
    private var currentAzimuth = 0f
    private var smoothedAzimuth = 0f

    private val simulationHandler = Handler(Looper.getMainLooper())
    private var isSimulating = false
    private var simulationAngle = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qibla)

        compassRotatingContainer = findViewById(R.id.compassRotatingContainer)
        tvQiblaDegree = findViewById(R.id.tvQiblaDegree)
        tvQiblaCardinal = findViewById(R.id.tvQiblaCardinal)
        tvQiblaDistance = findViewById(R.id.tvQiblaDistance)
        tvQiblaStatus = findViewById(R.id.tvQiblaStatus)
        tvQiblaLocation = findViewById(R.id.tvQiblaLocation)

        // Load location from prefs
        val prefs = getSharedPreferences("sajda_prefs", MODE_PRIVATE)
        val locationName = prefs.getString("selected_location", "Bandung, Jawa Barat") ?: "Bandung, Jawa Barat"
        tvQiblaLocation.text = "📍 Lokasi: $locationName"

        calculateQibla(locationName)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (accelerometer == null || magnetometer == null) {
            startSimulationFallback("Sensor kompas tidak tersedia di perangkat ini. Mode simulasi aktif.")
        }

        findViewById<Button>(R.id.btnCalibrate).setOnClickListener {
            Toast.makeText(this, "Kalibrasi Ulang Berhasil! Sensor disetel ulang.", Toast.LENGTH_SHORT).show()
            smoothedAzimuth = 0f
            if (!isSimulating && (accelerometer == null || magnetometer == null)) {
                startSimulationFallback("Simulasi arah kiblat direset.")
            }
        }

        // Bottom Navigation
        findViewById<LinearLayout>(R.id.navHome).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navJadwal).setOnClickListener {
            startActivity(Intent(this, JadwalActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navQibla).setOnClickListener { /* Already here */ }
        findViewById<LinearLayout>(R.id.navTracker).setOnClickListener {
            startActivity(Intent(this, TrackerActivity::class.java))
            finish()
        }
    }

    private fun calculateQibla(locationName: String) {
        val (latU, lonU) = getCoordinatesForCity(locationName)
        val latK = 21.4225
        val lonK = 39.8262

        val phi1 = Math.toRadians(latU)
        val lambda1 = Math.toRadians(lonU)
        val phi2 = Math.toRadians(latK)
        val lambda2 = Math.toRadians(lonK)

        // Bearing calculation
        val deltaLambda = lambda2 - lambda1
        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val theta = Math.toDegrees(atan2(y, x))
        qiblaBearing = (theta + 360.0) % 360.0

        // Distance calculation (Haversine)
        val R = 6371.0 // Earth radius in km
        val dPhi = phi2 - phi1
        val dLambda = lambda2 - lambda1
        val a = sin(dPhi / 2).pow(2.0) + cos(phi1) * cos(phi2) * sin(dLambda / 2).pow(2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        distanceKm = R * c

        val df = DecimalFormat("#,###")
        tvQiblaDistance.text = "≈ ${df.format(distanceKm)} km"
        tvQiblaDegree.text = "${qiblaBearing.toInt()}°"
        tvQiblaCardinal.text = getCardinalDirection(qiblaBearing)
    }

    private fun getCoordinatesForCity(city: String): Pair<Double, Double> {
        return when {
            city.contains("Bandung", ignoreCase = true) -> Pair(-6.9175, 107.6191)
            city.contains("Jakarta", ignoreCase = true) -> Pair(-6.2088, 106.8456)
            city.contains("Surabaya", ignoreCase = true) -> Pair(-7.2575, 112.7521)
            city.contains("Yogyakarta", ignoreCase = true) -> Pair(-7.7956, 110.3695)
            city.contains("Semarang", ignoreCase = true) -> Pair(-6.9667, 110.4167)
            city.contains("Medan", ignoreCase = true) -> Pair(3.5952, 98.6722)
            city.contains("Makassar", ignoreCase = true) -> Pair(-5.1477, 119.4327)
            city.contains("Banjar", ignoreCase = true) -> Pair(-7.3653, 108.5681)
            else -> Pair(-6.9175, 107.6191)
        }
    }

    private fun getCardinalDirection(bearing: Double): String {
        val directions = arrayOf("Utara", "Timur Laut", "Timur", "Tenggara", "Selatan", "Barat Daya", "Barat", "Barat Laut", "Utara")
        val index = ((bearing + 22.5) % 360 / 45).toInt()
        return "Ke " + directions[index]
    }

    private fun startSimulationFallback(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        isSimulating = true
        simulationHandler.post(object : Runnable {
            override fun run() {
                if (isSimulating) {
                    simulationAngle = (simulationAngle + 1.5f) % 360f
                    updateCompassUI(simulationAngle)
                    simulationHandler.postDelayed(this, 50)
                }
            }
        })
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (isSimulating || event == null) return

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, gravity, 0, event.values.size)
            hasGravity = true
        } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, geomagnetic, 0, event.values.size)
            hasGeomagnetic = true
        }

        if (hasGravity && hasGeomagnetic) {
            val R = FloatArray(9)
            val I = FloatArray(9)
            if (SensorManager.getRotationMatrix(R, I, gravity, geomagnetic)) {
                val orientation = FloatArray(3)
                SensorManager.getOrientation(R, orientation)
                currentAzimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
                currentAzimuth = (currentAzimuth + 360f) % 360f

                // Low-pass filter for smooth movement
                smoothedAzimuth = lowPassFilter(currentAzimuth, smoothedAzimuth)
                updateCompassUI(smoothedAzimuth)
            }
        }
    }

    private fun lowPassFilter(current: Float, smoothed: Float): Float {
        val alpha = 0.15f // smoothing factor
        var diff = current - smoothed
        while (diff < -180f) diff += 360f
        while (diff > 180f) diff -= 360f
        return smoothed + alpha * diff
    }

    private fun updateCompassUI(azimuth: Float) {
        val needleRotation = (qiblaBearing.toFloat() - azimuth + 360f) % 360f
        compassRotatingContainer.rotation = needleRotation

        // Check alignment within ±5° tolerance
        val diffFromQibla = abs(needleRotation)
        if (diffFromQibla <= 5f || diffFromQibla >= 355f) {
            tvQiblaStatus.text = "MENGHADAP KIBLAT 🕋✨"
            tvQiblaStatus.setTextColor(Color.parseColor("#2ECC71"))
        } else {
            tvQiblaStatus.text = "Sesuaikan arah perangkat Anda"
            tvQiblaStatus.setTextColor(Color.parseColor("#D4AF37"))
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onResume() {
        super.onResume()
        if (!isSimulating) {
            accelerometer?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
            magnetometer?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        simulationHandler.removeCallbacksAndMessages(null)
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        simulationHandler.removeCallbacksAndMessages(null)
    }
}
