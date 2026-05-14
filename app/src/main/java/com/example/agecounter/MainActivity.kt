package com.example.agecounter

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var dobEditText: EditText
    private lateinit var ageDisplayTextView: TextView
    private lateinit var setDateButton: Button
    private lateinit var sharedPreferences: SharedPreferences
    private var updateThread: Thread? = null
    @Volatile
    private var isRunning = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize UI elements
        dobEditText = findViewById(R.id.dobEditText)
        ageDisplayTextView = findViewById(R.id.ageDisplayTextView)
        setDateButton = findViewById(R.id.setDateButton)

        // Initialize SharedPreferences to store DOB
        sharedPreferences = getSharedPreferences("AgeCalculator", Context.MODE_PRIVATE)

        // Load previously saved DOB if exists
        val savedDob = sharedPreferences.getString("dateOfBirth", null)
        if (savedDob != null) {
            dobEditText.setText(savedDob)
        }

        // Set button click listener
        setDateButton.setOnClickListener {
            val dobString = dobEditText.text.toString()
            if (dobString.isNotEmpty()) {
                // Save DOB to SharedPreferences
                sharedPreferences.edit().putString("dateOfBirth", dobString).apply()
                // Update UI immediately
                val age = AgeCalculator.calculateAge(dobString)
                ageDisplayTextView.text = String.format("Age: %.9f years", age)
                // Start updating age display
                startAgeUpdater()
                
                // Refresh widget by starting service
                val intent = Intent(this, WidgetUpdateService::class.java)
                ContextCompat.startForegroundService(this, intent)
            }
        }

        // If DOB already exists, start updater
        if (savedDob != null) {
            startAgeUpdater()
        }
    }

    private fun startAgeUpdater() {
        // Stop current thread
        isRunning = false
        // No join here to avoid blocking UI thread if thread is stuck, 
        // volatile isRunning handles the loop.
        
        isRunning = true
        updateThread = thread {
            while (isRunning) {
                val dobString = sharedPreferences.getString("dateOfBirth", null)
                if (dobString != null) {
                    val age = AgeCalculator.calculateAge(dobString)
                    if (isRunning) {
                        runOnUiThread {
                            ageDisplayTextView.text = String.format("Age: %.9f years", age)
                        }
                    }
                }
                // Update every 100ms for smooth counter
                try {
                    Thread.sleep(100)
                } catch (e: InterruptedException) {
                    break
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        isRunning = false
    }

    override fun onResume() {
        super.onResume()
        val savedDob = sharedPreferences.getString("dateOfBirth", null)
        if (savedDob != null) {
            startAgeUpdater()
        }
    }
}
