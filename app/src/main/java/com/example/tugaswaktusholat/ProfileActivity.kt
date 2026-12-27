package com.example.tugaswaktusholat

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        findViewById<ImageView>(R.id.btnBackProfile).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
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
        findViewById<LinearLayout>(R.id.navQibla).setOnClickListener {
            startActivity(Intent(this, QiblaActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navProfile).setOnClickListener { /* Already here */ }
    }
}
