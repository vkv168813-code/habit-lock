package com.vishwa.habitlock

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Calendar

class MainActivity : Activity() {

    private val tasks = listOf(
        Triple("study", "படிப்பு (1 மணி)", 60),
        Triple("morning", "காலை workout (15 நிமிஷம்)", 15),
        Triple("evening", "மாலை workout (15 நிமிஷம்)", 15),
        Triple("english", "English (30 நிமிஷம்)", 30)
    )

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("habit", Context.MODE_PRIVATE)
        resetIfNewDay(prefs)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(40, 80, 40, 40)
        root.setBackgroundColor(Color.parseColor("#101418"))

        status = TextView(this)
        status.textSize = 18f
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER
        root.addView(status)

        for ((key, label, minutes) in tasks) {
            val btn = Button(this)
            btn.text = label
            btn.setOnClickListener {
                if (prefs.getBoolean("done_$key", false)) {
                    status.text = "இந்த டாஸ்க் இன்னைக்கு முடிஞ்சது"
                } else {
                    prefs.edit().putBoolean("done_$key", true).apply()
                    val now = System.currentTimeMillis()
                    val base = maxOf(now, prefs.getLong("unlock_until", 0L))
                    prefs.edit().putLong("unlock_until", base + minutes * 60000L).apply()
                    btn.isEnabled = false
                    refresh(prefs)
                }
            }
            if (prefs.getBoolean("done_$key", false)) btn.isEnabled = false
            root.addView(btn)
        }

        val access = Button(this)
        access.text = "Accessibility settings திற"
        access.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        root.addView(access)

        setContentView(root)
        refresh(prefs)
    }

    override fun onResume() {
        super.onResume()
        refresh(getSharedPreferences("habit", Context.MODE_PRIVATE))
    }

    private fun refresh(prefs: android.content.SharedPreferences) {
        val left = prefs.getLong("unlock_until", 0L) - System.currentTimeMillis()
        val locked = intent?.getStringExtra("locked_app")
        status.text = if (left > 0) {
            "Instagram, Facebook, YouTube திறந்திருக்கு\nமீதம்: " + (left / 60000) + " நிமிஷம்"
        } else if (locked != null) {
            "லாக் ஆகியிருக்கு. டாஸ்க் முடிச்சு டிக் பண்ணுங்க."
        } else {
            "எல்லாம் லாக். டாஸ்க் முடிச்சா திறக்கும்."
        }
    }

    private fun resetIfNewDay(prefs: android.content.SharedPreferences) {
        val cal = Calendar.getInstance()
        val today = cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
        if (prefs.getInt("day", 0) != today) {
            prefs.edit().clear().putInt("day", today).apply()
        }
    }
}
