package com.example.tugaswaktusholat

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class TasbihActivity : AppCompatActivity() {

    private var count = 0
    private var target = 33

    private val historyList = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_tasbih)


        // ==========================================
        // INITIALIZE COMPONENTS
        // ==========================================

        val btnBackTasbih =
            findViewById<ImageView>(R.id.btnBackTasbih)

        val etZikrName =
            findViewById<AutoCompleteTextView>(R.id.etZikrName)

        val etZikrTarget =
            findViewById<EditText>(R.id.etZikrTarget)

        val tvCounter =
            findViewById<TextView>(R.id.tvCounter)

        val btnReset =
            findViewById<Button>(R.id.btnReset)

        val cardCounterContainer =
            findViewById<FrameLayout>(R.id.cardCounterContainer)

        val progressBar =
            findViewById<ProgressBar>(R.id.progressBar)

        val tvProgressText =
            findViewById<TextView>(R.id.tvProgressText)

        val tvTargetLabel =
            findViewById<TextView>(R.id.tvTargetLabel)

        val tvHistory =
            findViewById<TextView>(R.id.tvHistory)


        // ==========================================
        // BACK BUTTON
        // ==========================================

        btnBackTasbih.apply {

            isClickable = true
            isFocusable = true

            setOnClickListener {
                finish()
            }
        }


        // ==========================================
        // ZIKIR DROPDOWN
        // ==========================================

        val zikrOptions = arrayOf(
            "Subhanallah",
            "Alhamdulillah",
            "Allahu Akbar",
            "Astaghfirullah",
            "La ilaha illallah"
        )

        // Custom dropdown adapter
        val adapter = ArrayAdapter(
            this,
            R.layout.item_tasbih_dropdown,
            zikrOptions
        )

        etZikrName.setAdapter(adapter)

        etZikrName.threshold = 0

        // Show dropdown when clicked
        etZikrName.setOnClickListener {
            etZikrName.showDropDown()
        }

        // Show dropdown when focused
        etZikrName.setOnFocusChangeListener { _, hasFocus ->

            if (hasFocus) {
                etZikrName.showDropDown()
            }
        }


        // ==========================================
        // UPDATE PROGRESS FUNCTION
        // ==========================================

        fun updateProgress() {

            val targetStr = etZikrTarget.text.toString()

            target = if (targetStr.isNotEmpty()) {
                targetStr.toIntOrNull() ?: 33
            } else {
                33
            }

            if (target < 1) {
                target = 1
            }

            tvTargetLabel.text = "Target: $target"

            progressBar.max = target

            progressBar.progress = count

            tvProgressText.text = "$count / $target"

            tvCounter.text = count.toString()
        }


        // ==========================================
        // INCREMENT COUNTER
        // ==========================================

        val incrementAction = {

            val targetStr = etZikrTarget.text.toString()

            target = if (targetStr.isNotEmpty()) {
                targetStr.toIntOrNull() ?: 33
            } else {
                33
            }

            if (target < 1) {
                target = 1
            }

            count++

            if (count >= target) {

                val zikrName = etZikrName.text.toString()
                    .ifEmpty {
                        "Zikir"
                    }

                Toast.makeText(
                    this,
                    "Alhamdulillah! Target $zikrName ($target) tercapai!",
                    Toast.LENGTH_SHORT
                ).show()


                // Save history

                val historyEntry =
                    "• $zikrName: $target selesai"

                historyList.add(0, historyEntry)

                tvHistory.text =
                    historyList.joinToString("\n")


                // Reset counter after target completed

                count = 0
            }

            updateProgress()
        }


        // ==========================================
        // COUNTER CLICK LISTENERS
        // ==========================================

        cardCounterContainer.setOnClickListener {
            incrementAction()
        }

        tvCounter.setOnClickListener {
            incrementAction()
        }


        // ==========================================
        // RESET BUTTON
        // ==========================================

        btnReset.setOnClickListener {

            count = 0

            updateProgress()

            Toast.makeText(
                this,
                "Hitungan di-reset ke 0",
                Toast.LENGTH_SHORT
            ).show()
        }


        // ==========================================
        // INITIAL UPDATE
        // ==========================================

        updateProgress()
    }
}